package com.crisissync.server.integration;

import com.crisissync.common.entity.Equipment;
import com.crisissync.common.protocol.EquipmentAction;
import il.ac.braude.ocsfplus.protocol.MessageEnvelope;
import ocsf.client.AbstractClient;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class ServerReadTest {

    public static void main(String[] args) throws Exception {

        BlockingQueue<MessageEnvelope> responses =
                new LinkedBlockingQueue<>();

        AbstractClient client =
                new AbstractClient("127.0.0.1", 5555) {

                    @Override
                    protected void handleMessageFromServer(Object msg) {

                        if (msg instanceof MessageEnvelope response) {
                            responses.offer(response);
                        }
                    }
                };

        try {

            client.openConnection();

            System.out.println("Connected to CrisisSync Server");

            MessageEnvelope request = MessageEnvelope.request(
                    EquipmentAction.GET_EQUIPMENT,
                    null
            );

            client.sendToServer(request);

            MessageEnvelope response =
                    responses.poll(10, TimeUnit.SECONDS);

            if (response == null) {
                throw new IllegalStateException("Response timeout");
            }

            if (!response.isOk()) {
                throw new IllegalStateException(
                        response.getErrorMessage());
            }

            if (!request.getCorrelationId().equals(
                    response.getCorrelationId())) {
                throw new IllegalStateException(
                        "Incorrect correlation ID");
            }

            if (!(response.getPayload() instanceof List<?> equipment)
                    || equipment.size() != 5
                    || !equipment.stream().allMatch(
                    Equipment.class::isInstance)) {

                throw new IllegalStateException(
                        "Invalid equipment response");
            }

            equipment.forEach(System.out::println);

            System.out.println("Total equipment: " + equipment.size());
            System.out.println("SERVER READ TEST PASSED");

        } finally {
            client.closeConnection();
        }
    }
}
