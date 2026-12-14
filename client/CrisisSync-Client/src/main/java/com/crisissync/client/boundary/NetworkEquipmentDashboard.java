
package com.crisissync.client.boundary;

import com.crisissync.client.control.CrisisSyncClient;
import com.crisissync.common.entity.Equipment;
import com.crisissync.common.entity.EquipmentStatus;
import com.crisissync.common.protocol.EquipmentAction;
import com.crisissync.common.protocol.EquipmentUpdateRequest;

import il.ac.braude.ocsfplus.protocol.ResponseStatus;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

public class NetworkEquipmentDashboard {

    private final CrisisSyncClient client;

    private final TableView<Equipment> table =
            new TableView<>();

    private final ComboBox<EquipmentStatus> statusBox =
            new ComboBox<>();

    private final TextField stationField =
            new TextField();

    private final Label selectedLabel =
            new Label("No equipment selected");

    private final Label feedbackLabel =
            new Label();

    private final Label broadcastLabel =
            new Label("Waiting for server updates...");

    private final Button updateButton =
            new Button("Update Equipment");

    private final Button refreshButton =
            new Button("Refresh Equipment");

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern(
                    "yyyy-MM-dd HH:mm:ss"
            );

    private Equipment editingSnapshot;

    private boolean applyingServerData = false;
    private boolean busy = false;
    private boolean active = true;

    public NetworkEquipmentDashboard(
            CrisisSyncClient client
    ) {
        this.client = client;
    }

    public void show(
            Stage stage,
            Runnable disconnectAction
    ) {

        Label title = new Label(
                "CrisisSync - Equipment Dashboard"
        );

        title.setStyle(
                "-fx-font-size: 26px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #1e3a5f;"
        );

        Label connectionLabel = new Label(
                "CONNECTED TO SERVER: " +
                        client.getHost() + ":" + client.getPort()
        );

        connectionLabel.setStyle(
                "-fx-text-fill: #16a34a;" +
                        "-fx-font-weight: bold;"
        );

        configureTable();
        configureForm();

        Button disconnectButton =
                new Button("Disconnect");

        styleButton(disconnectButton, "#dc2626");

        disconnectButton.setOnAction(
                event -> disconnectAction.run()
        );

        HBox toolbar = new HBox(
                15,
                refreshButton,
                disconnectButton
        );

        toolbar.setAlignment(Pos.CENTER_RIGHT);

        Label formTitle = new Label("Update Equipment");

        formTitle.setStyle(
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #1e3a5f;"
        );

        VBox statusContainer = new VBox(
                5,
                new Label("New Status"),
                statusBox
        );

        VBox stationContainer = new VBox(
                5,
                new Label("New Station ID"),
                stationField
        );

        HBox fields = new HBox(
                20,
                statusContainer,
                stationContainer,
                updateButton
        );

        fields.setAlignment(Pos.BOTTOM_LEFT);

        feedbackLabel.setWrapText(true);

        VBox updateForm = new VBox(
                12,
                formTitle,
                selectedLabel,
                fields,
                feedbackLabel
        );

        updateForm.setPadding(new Insets(20));

        updateForm.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-border-color: #dbe3ed;" +
                        "-fx-border-radius: 10px;"
        );

        Label broadcastTitle =
                new Label("Live Broadcast");

        broadcastTitle.setStyle(
                "-fx-font-size: 17px;" +
                        "-fx-font-weight: bold;"
        );

        broadcastLabel.setWrapText(true);

        broadcastLabel.setStyle(
                "-fx-text-fill: #2563eb;" +
                        "-fx-font-weight: bold;"
        );

        VBox broadcastPanel = new VBox(
                10,
                broadcastTitle,
                broadcastLabel
        );

        broadcastPanel.setPadding(new Insets(15));

        broadcastPanel.setStyle(
                "-fx-background-color: #eaf2ff;" +
                        "-fx-background-radius: 10px;"
        );

        VBox root = new VBox(
                15,
                title,
                connectionLabel,
                toolbar,
                table,
                updateForm,
                broadcastPanel
        );

        root.setPadding(new Insets(25));
        root.setAlignment(Pos.TOP_CENTER);

        root.setStyle(
                "-fx-background-color: #f4f7fb;"
        );

        VBox.setVgrow(table, Priority.ALWAYS);

        stage.setTitle(
                "CrisisSync - Equipment Dashboard"
        );

        stage.setResizable(true);

        stage.setScene(
                new Scene(root, 1100, 800)
        );

        stage.show();
        stage.sizeToScene();
        stage.centerOnScreen();

        client.registerBroadcastListener(
                EquipmentAction.EQUIPMENT_UPDATED,
                message -> {

                    if (!active) {
                        return;
                    }

                    if (message.getPayload()
                            instanceof Equipment updated) {

                        receiveBroadcast(updated);

                    } else {

                        showError(
                                "Invalid broadcast payload."
                        );
                    }
                }
        );

        loadEquipment("Equipment loaded from server.");
    }

    private void configureTable() {

        table.getColumns().add(
                createColumn(
                        "ID",
                        Equipment::equipmentId,
                        65
                )
        );

        table.getColumns().add(
                createColumn(
                        "Equipment Type",
                        Equipment::equipmentType,
                        180
                )
        );

        table.getColumns().add(
                createColumn(
                        "Status",
                        Equipment::status,
                        125
                )
        );

        table.getColumns().add(
                createColumn(
                        "Station ID",
                        Equipment::currentStationId,
                        90
                )
        );

        table.getColumns().add(
                createColumn(
                        "Engine Hours",
                        Equipment::engineHours,
                        110
                )
        );

        table.getColumns().add(
                createColumn(
                        "Last Update",
                        item -> item.lastStatusUpdate() == null
                                ? ""
                                : item.lastStatusUpdate()
                                .format(DATE_FORMAT),
                        180
                )
        );

        table.getColumns().add(
                createColumn(
                        "Version",
                        Equipment::version,
                        75
                )
        );

        table.setPlaceholder(
                new Label("Waiting for server data...")
        );

        table.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, selected) -> {

                    if (applyingServerData) {
                        return;
                    }

                    if (selected != null &&
                            editingSnapshot != null &&
                            selected.equipmentId() ==
                                    editingSnapshot.equipmentId()) {

                        return;
                    }

                    selectEquipment(selected);
                });
    }

    private void configureForm() {

        statusBox.getItems().addAll(
                EquipmentStatus.values()
        );

        statusBox.setPromptText("Select status");
        statusBox.setPrefWidth(200);

        stationField.setPromptText("Enter station ID");
        stationField.setPrefWidth(180);

        styleButton(updateButton, "#2563eb");
        styleButton(refreshButton, "#475569");

        updateButton.setOnAction(
                event -> updateEquipment()
        );

        refreshButton.setOnAction(
                event -> loadEquipment(
                        "Equipment refreshed successfully."
                )
        );

        updateControls();
    }

    private void loadEquipment(String successMessage) {

        if (!active || busy) {
            return;
        }

        setBusy(true);

        showWarning("Loading equipment from server...");

        client.sendAsync(
                        EquipmentAction.GET_EQUIPMENT,
                        null
                ).orTimeout(10, TimeUnit.SECONDS)
                .whenComplete((response, error) ->

                        Platform.runLater(() -> {

                            if (!active) {
                                return;
                            }

                            setBusy(false);

                            if (error != null) {

                                showError(
                                        "Failed to load equipment: " +
                                                errorMessage(error)
                                );

                                return;
                            }

                            if (!response.isOk()) {

                                showError(response.getErrorMessage());
                                return;
                            }

                            if (!(response.getPayload()
                                    instanceof List<?> equipmentList)) {

                                showError("Invalid equipment list.");
                                return;
                            }

                            for (Object item : equipmentList) {

                                if (!(item instanceof Equipment)) {

                                    showError("Invalid equipment data.");
                                    return;
                                }
                            }

                            for (Object item : equipmentList) {

                                mergeEquipment((Equipment) item);
                            }

                            // An explicit refresh starts a new edit
                            // using the latest server version.
                            if (editingSnapshot != null) {

                                selectEquipment(
                                        findEquipment(
                                                editingSnapshot.equipmentId()
                                        )
                                );
                            }

                            showSuccess(successMessage);
                        })
                );
    }

    private void updateEquipment() {

        if (!active || busy || editingSnapshot == null) {
            return;
        }

        if (statusBox.getValue() == null) {

            showError("Please select a status.");
            return;
        }

        int stationId;

        try {

            stationId = Integer.parseInt(
                    stationField.getText().trim()
            );

            if (stationId <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            showError(
                    "Station ID must be a positive integer."
            );

            return;
        }

        // Always send the version captured when editing began.
        EquipmentUpdateRequest request =
                new EquipmentUpdateRequest(
                        editingSnapshot.equipmentId(),
                        statusBox.getValue(),
                        stationId,
                        editingSnapshot.version()
                );

        setBusy(true);

        showWarning(
                "Sending update request to server..."
        );

        client.sendAsync(
                        EquipmentAction.UPDATE_EQUIPMENT,
                        request
                ).orTimeout(10, TimeUnit.SECONDS)
                .whenComplete((response, error) ->

                        Platform.runLater(() -> {

                            if (!active) {
                                return;
                            }

                            setBusy(false);

                            if (error != null) {

                                showError(
                                        "Update response failed: " +
                                                errorMessage(error) +
                                                ". Refresh before retrying."
                                );

                                return;
                            }

                            if (response.isOk()) {

                                if (response.getPayload()
                                        instanceof Equipment updated) {

                                    mergeEquipment(updated);

                                    selectEquipment(
                                            findEquipment(
                                                    updated.equipmentId()
                                            )
                                    );

                                    showSuccess(
                                            "Equipment " +
                                                    updated.equipmentId() +
                                                    " updated successfully."
                                    );

                                } else {

                                    showError("Invalid update response.");
                                }

                            } else if (response.getStatus()
                                    == ResponseStatus.CONFLICT) {

                                showConflict(
                                        response.getErrorMessage()
                                );

                            } else {

                                showError(
                                        response.getErrorMessage()
                                );
                            }
                        })
                );
    }

    private void receiveBroadcast(Equipment updated) {

        Equipment previous =
                findEquipment(updated.equipmentId());

        if (previous != null &&
                previous.version() > updated.version()) {

            return;
        }

        mergeEquipment(updated);

        broadcastLabel.setText(
                "[SERVER BROADCAST] Equipment " +
                        updated.equipmentId() +
                        " | Status: " + updated.status() +
                        " | Station: " + updated.currentStationId() +
                        " | Version: " + updated.version()
        );

        if (editingSnapshot != null &&
                editingSnapshot.equipmentId() ==
                        updated.equipmentId() &&
                editingSnapshot.version() < updated.version() &&
                !busy) {

            showWarning(
                    "Equipment changed on server. " +
                            "Your pending edit uses an older version."
            );
        }
    }

    private void mergeEquipment(Equipment updated) {

        Equipment previous =
                findEquipment(updated.equipmentId());

        if (previous != null &&
                previous.version() >= updated.version()) {

            return;
        }

        Integer selectedId =
                editingSnapshot == null
                        ? null
                        : editingSnapshot.equipmentId();

        applyingServerData = true;

        try {

            if (previous == null) {

                table.getItems().add(updated);

            } else {

                int index =
                        table.getItems().indexOf(previous);

                table.getItems().set(index, updated);
            }

            // Update the table selection without changing
            // the original editing snapshot.
            if (selectedId != null) {

                Equipment selected =
                        findEquipment(selectedId);

                table.getSelectionModel().clearSelection();

                if (selected != null) {

                    table.getSelectionModel().select(selected);
                }
            }

        } finally {

            applyingServerData = false;
        }
    }

    private Equipment findEquipment(int id) {

        for (Equipment item : table.getItems()) {

            if (item.equipmentId() == id) {
                return item;
            }
        }

        return null;
    }

    private void selectEquipment(Equipment selected) {

        editingSnapshot = selected;

        if (selected == null) {

            selectedLabel.setText("No equipment selected");

            statusBox.setValue(null);
            stationField.clear();

        } else {

            selectedLabel.setText(
                    "Selected Equipment: " +
                            selected.equipmentId() +
                            " - " + selected.equipmentType() +
                            " | Editing Version: " +
                            selected.version()
            );

            statusBox.setValue(selected.status());

            stationField.setText(
                    String.valueOf(selected.currentStationId())
            );
        }

        feedbackLabel.setText("");

        updateControls();
    }

    private void showConflict(String message) {

        setBusy(true);

        showWarning("Update rejected by server.");

        Alert alert = new Alert(
                Alert.AlertType.WARNING
        );

        alert.setTitle("Conflict Alert");

        alert.setHeaderText(
                "Equipment Update Conflict"
        );

        alert.setContentText(
                message == null
                        ? "Equipment was modified or is unavailable."
                        : message
        );

        alert.initOwner(table.getScene().getWindow());

        alert.showAndWait();

        if (active) {

            setBusy(false);

            loadEquipment(
                    "Conflict received. Latest equipment loaded."
            );
        }
    }

    private void setBusy(boolean value) {

        busy = value;
        updateControls();
    }

    private void updateControls() {

        boolean disabled =
                busy || editingSnapshot == null || !active;

        updateButton.setDisable(disabled);
        statusBox.setDisable(disabled);
        stationField.setDisable(disabled);

        table.setDisable(busy || !active);

        refreshButton.setDisable(busy || !active);
    }

    public void deactivate() {

        active = false;
        updateControls();
    }

    private void showSuccess(String message) {

        setFeedback(message, "#16a34a");
    }

    private void showError(String message) {

        setFeedback(
                message == null
                        ? "Unknown server error."
                        : message,
                "#dc2626"
        );
    }

    private void showWarning(String message) {

        setFeedback(message, "#d97706");
    }

    private void setFeedback(
            String message,
            String color
    ) {

        feedbackLabel.setText(message);

        feedbackLabel.setStyle(
                "-fx-text-fill: " + color + ";" +
                        "-fx-font-weight: bold;"
        );
    }

    private String errorMessage(Throwable error) {

        Throwable cause =
                error.getCause() == null
                        ? error
                        : error.getCause();

        return cause.getMessage() == null
                ? cause.getClass().getSimpleName()
                : cause.getMessage();
    }

    private void styleButton(
            Button button,
            String color
    ) {

        button.setStyle(
                "-fx-background-color: " + color + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 10px 15px;" +
                        "-fx-cursor: hand;"
        );
    }

    private <T> TableColumn<Equipment, T> createColumn(
            String title,
            Function<Equipment, T> getter,
            double width
    ) {

        TableColumn<Equipment, T> column =
                new TableColumn<>(title);

        column.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        getter.apply(data.getValue())
                )
        );

        column.setPrefWidth(width);

        return column;
    }
}
