
package com.crisissync.client.control;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class MockEquipmentControl {

    public record EquipmentRow(
            int id,
            String type,
            String status,
            int stationId,
            int engineHours,
            String lastUpdate,
            int version
    ) {}

    public enum ResultType {
        SUCCESS,
        CONFLICT,
        ERROR
    }

    public record UpdateResult(
            ResultType type,
            String message
    ) {}

    private final List<EquipmentRow> equipment =
            new ArrayList<>();

    private Consumer<EquipmentRow> broadcastListener =
            item -> {};

    public MockEquipmentControl() {

        equipment.addAll(List.of(
                new EquipmentRow(
                        101, "Ambulance", "Available",
                        1, 420, currentTime(), 1),

                new EquipmentRow(
                        102, "FireTruck", "Available",
                        1, 890, currentTime(), 1),

                new EquipmentRow(
                        103, "Bulldozer", "OutOfService",
                        2, 1540, currentTime(), 1),

                new EquipmentRow(
                        104, "DecontaminationTent", "Available",
                        3, 110, currentTime(), 1),

                new EquipmentRow(
                        105, "Generator", "Reserved",
                        2, 630, currentTime(), 1)
        ));
    }

    public List<EquipmentRow> getEquipment() {
        return List.copyOf(equipment);
    }

    public void setBroadcastListener(
            Consumer<EquipmentRow> listener
    ) {
        this.broadcastListener = listener;
    }

    public EquipmentRow findEquipment(int id) {

        return equipment.stream()
                .filter(item -> item.id() == id)
                .findFirst()
                .orElse(null);
    }

    public UpdateResult updateEquipment(
            int id,
            String newStatus,
            int newStationId,
            int expectedVersion
    ) {

        EquipmentRow current = findEquipment(id);

        if (current == null) {
            return new UpdateResult(
                    ResultType.ERROR,
                    "Equipment was not found."
            );
        }

        if (current.version() != expectedVersion) {
            return new UpdateResult(
                    ResultType.CONFLICT,
                    "Equipment was updated by another client. " +
                            "Review the latest data and try again."
            );
        }

        if (newStatus == null ||
                !List.of("Available", "Reserved",
                        "OutOfService").contains(newStatus)) {

            return new UpdateResult(
                    ResultType.ERROR,
                    "Invalid equipment status."
            );
        }

        if (newStationId <= 0) {
            return new UpdateResult(
                    ResultType.ERROR,
                    "Station ID must be a positive integer."
            );
        }

        if (newStatus.equals(current.status())
                && newStationId == current.stationId()) {

            return new UpdateResult(
                    ResultType.ERROR,
                    "No changes were made."
            );
        }

        if ("Reserved".equals(newStatus)
                && !"Available".equals(current.status())) {

            return new UpdateResult(
                    ResultType.CONFLICT,
                    "Equipment is no longer available " +
                            "for reservation."
            );
        }

        EquipmentRow updated = new EquipmentRow(
                current.id(),
                current.type(),
                newStatus,
                newStationId,
                current.engineHours(),
                currentTime(),
                current.version() + 1
        );

        saveAndBroadcast(current, updated);

        return new UpdateResult(
                ResultType.SUCCESS,
                "Equipment " + id +
                        " updated successfully (Mock)."
        );
    }

    public UpdateResult simulateExternalUpdate(int id) {

        EquipmentRow current = findEquipment(id);

        if (current == null) {
            return new UpdateResult(
                    ResultType.ERROR,
                    "Equipment was not found."
            );
        }

        if (!"Available".equals(current.status())) {
            return new UpdateResult(
                    ResultType.ERROR,
                    "Select an available equipment item."
            );
        }

        EquipmentRow updated = new EquipmentRow(
                current.id(),
                current.type(),
                "Reserved",
                4,
                current.engineHours(),
                currentTime(),
                current.version() + 1
        );

        saveAndBroadcast(current, updated);

        return new UpdateResult(
                ResultType.SUCCESS,
                "External update received. " +
                        "Your pending request uses an older version."
        );
    }

    private void saveAndBroadcast(
            EquipmentRow current,
            EquipmentRow updated
    ) {

        int index = equipment.indexOf(current);

        equipment.set(index, updated);

        broadcastListener.accept(updated);
    }

    private String currentTime() {

        return LocalDateTime.now().format(
                DateTimeFormatter.ofPattern(
                        "yyyy-MM-dd HH:mm:ss"
                )
        );
    }
}
