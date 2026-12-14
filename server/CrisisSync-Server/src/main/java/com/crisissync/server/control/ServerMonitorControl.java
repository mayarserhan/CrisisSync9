package com.crisissync.server.control;

import com.crisissync.server.dao.DatabaseConnection;

import java.sql.Connection;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ServerMonitorControl {

    public enum ConnectionStatus {
        CONNECTED,
        DISCONNECTED
    }

    public record ClientInfo(
            String clientId,
            String ipAddress,
            String hostName,
            ConnectionStatus status
    ) {}

    private final Map<String, ClientInfo> clients =
            new LinkedHashMap<>();

    private final List<String> auditLog =
            new ArrayList<>();

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    public synchronized void clientConnected(
            String clientId,
            String ipAddress,
            String hostName
    ) {

        clients.put(clientId, new ClientInfo(
                clientId,
                ipAddress,
                hostName,
                ConnectionStatus.CONNECTED
        ));

        log("[CONNECTED] " + clientId
                + " | IP: " + ipAddress
                + " | Host: " + hostName);
    }

    public synchronized void clientDisconnected(
            String clientId,
            String reason
    ) {

        ClientInfo client = clients.get(clientId);

        if (client != null
                && client.status() == ConnectionStatus.CONNECTED) {

            clients.put(clientId, new ClientInfo(
                    client.clientId(),
                    client.ipAddress(),
                    client.hostName(),
                    ConnectionStatus.DISCONNECTED
            ));

            log("[DISCONNECTED] " + clientId
                    + " | Reason: " + reason);
        }
    }

    public synchronized void log(String message) {

        String entry = LocalDateTime.now().format(TIME_FORMAT)
                + " " + message;

        auditLog.add(entry);

        System.out.println(entry);
    }

    public synchronized List<ClientInfo> getClients() {
        return List.copyOf(clients.values());
    }

    public synchronized List<String> getAuditLog() {
        return List.copyOf(auditLog);
    }

    /**
     * Checks database health without blocking synchronized monitoring operations.
     * Call from a background thread, not the JavaFX Application Thread.
     */
    public boolean isDatabaseConnected() {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return connection.isValid(2);
        } catch (Exception exception) {
            return false;
        }
    }

    public synchronized long getConnectedCount() {

        return clients.values().stream()
                .filter(client ->
                        client.status() == ConnectionStatus.CONNECTED)
                .count();
    }
}
