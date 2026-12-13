package com.crisissync.server.integration;

import com.crisissync.common.entity.Equipment;
import com.crisissync.common.entity.EquipmentStatus;
import com.crisissync.common.protocol.EquipmentAction;
import com.crisissync.common.protocol.EquipmentUpdateRequest;

import il.ac.braude.ocsfplus.protocol.MessageEnvelope;
import il.ac.braude.ocsfplus.protocol.ResponseStatus;
import ocsf.client.AbstractClient;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ServerRaceConditionTest {

    private static class TestClient extends AbstractClient {

        private final BlockingQueue<MessageEnvelope> messages =
                new LinkedBlockingQueue<>();

        TestClient() {
            super("127.0.0.1", 5555);
        }

        @Override
        protected void handleMessageFromServer(Object msg) {
            if (msg instanceof MessageEnvelope envelope) {
                messages.offer(envelope);
            }
        }

        MessageEnvelope receive() throws Exception {

            MessageEnvelope message =
                    messages.poll(10, TimeUnit.SECONDS);

            if (message == null) {
                throw new IllegalStateException("Response timeout");
            }

            return message;
        }

        Equipment readEquipment() throws Exception {

            MessageEnvelope request = MessageEnvelope.request(
                    EquipmentAction.GET_EQUIPMENT, null);

            sendToServer(request);

            MessageEnvelope response = receive();

            check(response.isOk()
                            && request.getCorrelationId().equals(
                            response.getCorrelationId()),
                    "READ request failed");

            if (!(response.getPayload() instanceof List<?> items)) {
                throw new IllegalStateException("Invalid equipment list");
            }

            for (Object item : items) {
                if (item instanceof Equipment equipment
                        && equipment.equipmentId() == 101) {
                    return equipment;
                }
            }

            throw new IllegalStateException("Equipment 101 not found");
        }
    }

    public static void main(String[] args) throws Exception {

        List<TestClient> clients = List.of(
                new TestClient(),
                new TestClient(),
                new TestClient()
        );

        List<MessageEnvelope> requests = new ArrayList<>();
        List<Equipment> broadcasts = new ArrayList<>();

        int successes = 0;
        int conflicts = 0;
        int winningStation = -1;

        Equipment winningEquipment = null;

        try {

            for (TestClient client : clients) {
                client.openConnection();
            }

            System.out.println("Three clients connected.");

            Equipment initial = clients.getFirst().readEquipment();

            check(initial.status() == EquipmentStatus.Available,
                    "Equipment 101 must be Available");

            int version = initial.version();

            for (int i = 0; i < clients.size(); i++) {

                check(initial.equals(clients.get(i).readEquipment()),
                        "Clients have different initial states");

                requests.add(MessageEnvelope.request(
                        EquipmentAction.UPDATE_EQUIPMENT,
                        new EquipmentUpdateRequest(
                                101,
                                EquipmentStatus.Reserved,
                                i + 2,
                                version
                        )
                ));
            }

            CyclicBarrier barrier = new CyclicBarrier(3);

            try (ExecutorService executor =
                         Executors.newFixedThreadPool(3)) {

                List<Future<?>> futures = new ArrayList<>();

                for (int i = 0; i < 3; i++) {

                    final int index = i;

                    futures.add(executor.submit(() -> {

                        barrier.await(10, TimeUnit.SECONDS);

                        clients.get(index).sendToServer(
                                requests.get(index));

                        return null;
                    }));
                }

                for (Future<?> future : futures) {
                    future.get(15, TimeUnit.SECONDS);
                }
            }

            for (int i = 0; i < 3; i++) {

                MessageEnvelope response = null;
                Equipment broadcast = null;

                for (int j = 0; j < 2; j++) {

                    MessageEnvelope message =
                            clients.get(i).receive();

                    if (message.isPush()
                            && message.isAction(
                            EquipmentAction.EQUIPMENT_UPDATED)) {

                        check(message.isOk(), "Invalid broadcast");

                        broadcast = message.payloadAs(Equipment.class);

                    } else if (requests.get(i).getCorrelationId()
                            .equals(message.getCorrelationId())) {

                        response = message;
                    }
                }

                check(response != null, "Missing update response");
                check(broadcast != null, "Missing broadcast");

                broadcasts.add(broadcast);

                if (response.isOk()) {

                    successes++;
                    winningStation = i + 2;
                    winningEquipment =
                            response.payloadAs(Equipment.class);

                } else if (response.getStatus()
                        == ResponseStatus.CONFLICT) {

                    conflicts++;

                } else {
                    throw new IllegalStateException(
                            "Unexpected response: " + response);
                }

                System.out.printf(
                        "Client %d | Station %d | %s%n",
                        i + 1,
                        i + 2,
                        response.getStatus()
                );

                System.out.println("Broadcast received: " + broadcast);
            }

            check(successes == 1, "Expected exactly one success");
            check(conflicts == 2, "Expected exactly two conflicts");
            check(winningEquipment != null, "Missing winning equipment");

            check(winningEquipment.equipmentId() == 101,
                    "Incorrect equipment ID");

            check(winningEquipment.version() == version + 1,
                    "Incorrect version");

            check(winningEquipment.status() == EquipmentStatus.Reserved,
                    "Incorrect final status");

            check(winningEquipment.currentStationId() == winningStation,
                    "Incorrect winning station");

            for (Equipment equipment : broadcasts) {
                check(winningEquipment.equals(equipment),
                        "Clients received different broadcasts");
            }

            for (TestClient client : clients) {
                check(winningEquipment.equals(client.readEquipment()),
                        "Final database state mismatch");
            }

            System.out.println();
            System.out.println("Successful updates: " + successes);
            System.out.println("Conflicts: " + conflicts);
            System.out.println("Broadcasts received: " + broadcasts.size());
            System.out.println("All clients synchronized.");
            System.out.println("SERVER RACE CONDITION TEST PASSED");

        } finally {

            for (TestClient client : clients) {
                try {
                    client.closeConnection();
                } catch (Exception e) {
                    System.err.println(e.getMessage());
                }
            }
        }
    }

    private static void check(boolean condition, String message) {

        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
