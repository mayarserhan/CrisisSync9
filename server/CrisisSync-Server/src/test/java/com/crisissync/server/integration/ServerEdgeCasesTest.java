package com.crisissync.server.integration;

import com.crisissync.common.entity.Equipment;
import com.crisissync.common.entity.EquipmentStatus;
import com.crisissync.common.protocol.EquipmentAction;
import com.crisissync.common.protocol.EquipmentUpdateRequest;
import il.ac.braude.ocsfplus.protocol.MessageEnvelope;
import il.ac.braude.ocsfplus.protocol.ResponseStatus;
import ocsf.client.AbstractClient;

import java.util.List;
import java.util.concurrent.*;

public class ServerEdgeCasesTest {

    private static final BlockingQueue<MessageEnvelope> messages =
            new LinkedBlockingQueue<>();

    private static final AbstractClient client =
            new AbstractClient("127.0.0.1", 5555) {

                @Override
                protected void handleMessageFromServer(Object msg) {
                    if (msg instanceof MessageEnvelope envelope) {
                        messages.offer(envelope);
                    }
                }
            };

    public static void main(String[] args) throws Exception {

        try {
            client.openConnection();

            Equipment initial = readEquipment();

            check(initial.status() == EquipmentStatus.Reserved,
                    "Equipment 101 must be Reserved");

            Equipment current = testUpdate(
                    "Stale version",
                    initial,
                    EquipmentStatus.Available,
                    initial.version() - 1,
                    ResponseStatus.CONFLICT
            );

            current = testUpdate(
                    "Already reserved",
                    current,
                    EquipmentStatus.Reserved,
                    current.version(),
                    ResponseStatus.CONFLICT
            );

            current = testUpdate(
                    "Release equipment",
                    current,
                    EquipmentStatus.Available,
                    current.version(),
                    ResponseStatus.OK
            );

            current = testUpdate(
                    "Reserve available equipment",
                    current,
                    EquipmentStatus.Reserved,
                    current.version(),
                    ResponseStatus.OK
            );

            current = testUpdate(
                    "Mark equipment out of service",
                    current,
                    EquipmentStatus.OutOfService,
                    current.version(),
                    ResponseStatus.OK
            );

            current = testUpdate(
                    "Restore equipment availability",
                    current,
                    EquipmentStatus.Available,
                    current.version(),
                    ResponseStatus.OK
            );

            System.out.println("-----------------------------");
            System.out.println("Final state: " + current);
            System.out.println("ALL 6 EDGE CASES PASSED");

        } finally {
            client.closeConnection();
        }
    }

    private static Equipment testUpdate(
            String testName,
            Equipment before,
            EquipmentStatus newStatus,
            int expectedVersion,
            ResponseStatus expectedResponse
    ) throws Exception {

        MessageEnvelope request = MessageEnvelope.request(
                EquipmentAction.UPDATE_EQUIPMENT,
                new EquipmentUpdateRequest(
                        101, newStatus, 1, expectedVersion)
        );

        client.sendToServer(request);

        MessageEnvelope response = null;
        Equipment broadcast = null;

        int expectedMessages =
                expectedResponse == ResponseStatus.OK ? 2 : 1;

        for (int i = 0; i < expectedMessages; i++) {

            MessageEnvelope message = receive();

            if (message.isPush()
                    && message.isAction(
                    EquipmentAction.EQUIPMENT_UPDATED)) {

                check(message.isOk(), "Invalid broadcast");

                broadcast = message.payloadAs(Equipment.class);

            } else if (request.getCorrelationId().equals(
                    message.getCorrelationId())) {

                response = message;
            }
        }

        check(response != null, "Missing response: " + testName);

        check(response.getStatus() == expectedResponse,
                "Unexpected response: " + testName);

        Equipment after = readEquipment();

        if (expectedResponse == ResponseStatus.OK) {

            check(after.status() == newStatus,
                    "Incorrect status");

            check(after.version() == before.version() + 1,
                    "Incorrect version");

            check(after.currentStationId() == 1,
                    "Incorrect station");

            check(after.equals(broadcast),
                    "Broadcast mismatch");

            check(after.equals(response.payloadAs(Equipment.class)),
                    "Response mismatch");

        } else {

            check(after.equals(before),
                    "Rejected request modified the equipment");
        }

        System.out.println("[PASS] " + testName);

        return after;
    }

    private static Equipment readEquipment() throws Exception {

        MessageEnvelope request = MessageEnvelope.request(
                EquipmentAction.GET_EQUIPMENT, null);

        client.sendToServer(request);

        MessageEnvelope response = receive();

        check(response.isOk()
                        && request.getCorrelationId().equals(
                        response.getCorrelationId()),
                "READ failed");

        if (response.getPayload() instanceof List<?> items) {

            for (Object item : items) {

                if (item instanceof Equipment equipment
                        && equipment.equipmentId() == 101) {

                    return equipment;
                }
            }
        }

        throw new IllegalStateException("Equipment not found");
    }

    private static MessageEnvelope receive() throws Exception {

        MessageEnvelope message =
                messages.poll(10, TimeUnit.SECONDS);

        if (message == null) {
            throw new IllegalStateException("Response timeout");
        }

        return message;
    }

    private static void check(boolean condition, String message) {

        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
