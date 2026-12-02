
package com.crisissync.server.dao;

import com.crisissync.common.entity.Equipment;
import com.crisissync.common.entity.EquipmentStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class DatabaseConnectionTest {

    public static void main(String[] args) throws Exception {

        EquipmentDAO dao = new EquipmentDAO();

        int equipmentId = 101;

        Equipment initial = dao.findById(equipmentId)
                .orElseThrow();

        if (initial.status() != EquipmentStatus.Available) {
            throw new IllegalStateException(
                    "Equipment must be Available before testing.");
        }

        int expectedVersion = initial.version();

        CyclicBarrier barrier = new CyclicBarrier(3);

        System.out.println("=== RACE CONDITION TEST ===");
        System.out.println("Initial state: " + initial);
        System.out.println();

        int successCount = 0;
        int winningStation = -1;

        try (ExecutorService executor =
                     Executors.newFixedThreadPool(3)) {

            List<Future<Boolean>> results = new ArrayList<>();

            for (int i = 1; i <= 3; i++) {

                final int clientId = i;
                final int stationId = i + 1;

                results.add(executor.submit(() -> {

                    barrier.await(10, TimeUnit.SECONDS);

                    boolean success = dao.tryUpdate(
                            equipmentId,
                            EquipmentStatus.Reserved,
                            stationId,
                            expectedVersion
                    );

                    System.out.printf(
                            "Client %d | Station %d | %s%n",
                            clientId,
                            stationId,
                            success ? "SUCCESS" : "CONFLICT"
                    );

                    return success;
                }));
            }

            for (int i = 0; i < results.size(); i++) {
                if (results.get(i).get()) {
                    successCount++;
                    winningStation = i + 2;
                }
            }
        }

        Equipment finalState = dao.findById(equipmentId)
                .orElseThrow();

        System.out.println();
        System.out.println("Successful updates: " + successCount);
        System.out.println("Conflicts: " + (3 - successCount));
        System.out.println("Final state: " + finalState);

        boolean passed =
                successCount == 1
                        && finalState.status() == EquipmentStatus.Reserved
                        && finalState.version() == expectedVersion + 1
                        && finalState.currentStationId() == winningStation;

        if (!passed) {
            throw new IllegalStateException(
                    "RACE CONDITION TEST FAILED");
        }

        System.out.println("RACE CONDITION TEST PASSED");
    }
}
