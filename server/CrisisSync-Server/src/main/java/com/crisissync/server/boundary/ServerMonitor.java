package com.crisissync.server.boundary;

import com.crisissync.server.control.CrisisSyncServer;
import com.crisissync.server.control.ServerMonitorControl;
import com.crisissync.server.dao.DatabaseConnection;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.Connection;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

public class ServerMonitor extends Application {

    private static final int DEFAULT_PORT = 5555;

    private CrisisSyncServer server;
    private ServerMonitorControl monitorControl;

    private Timeline refreshTimer;

    private ScheduledExecutorService databaseChecker;

    private final ObservableList<ServerMonitorControl.ClientInfo> clients =
            FXCollections.observableArrayList();

    private TableView<ServerMonitorControl.ClientInfo> clientTable;

    private TextArea auditLog;

    private Label connectedCount;
    private Label serverStatus;
    private Label databaseStatus;
    private Label portLabel;

    private List<String> previousLogs = List.of();

    @Override
    public void start(Stage stage) {

        connectedCount = new Label("0");
        serverStatus = new Label("STOPPED");
        databaseStatus = new Label("CHECKING...");
        int port;

        try {
            port = readPort();
        } catch (IllegalArgumentException exception) {
            showStartupError(stage, exception.getMessage());
            return;
        }

        portLabel = new Label(String.valueOf(port));

        clientTable = new TableView<>(clients);
        auditLog = new TextArea();

        VBox root = createView();

        stage.setTitle("CrisisSync - Live Server Monitor");
        stage.setScene(new Scene(root, 1150, 800));
        stage.show();

        try {

            server = new CrisisSyncServer(port);

            monitorControl = server.getMonitorControl();

            server.listen();

            setServerStatus(true);

            monitorControl.log(
                    "[SERVER] CrisisSync Server started on port " + port
            );

            monitorControl.log(
                    "[SERVER] Waiting for client connections..."
            );

            startRefreshTimer();
            startDatabaseChecker();

        } catch (Exception exception) {

            setServerStatus(false);

            auditLog.appendText(
                    "[ERROR] Server startup failed: "
                            + exception.getMessage()
                            + System.lineSeparator()
            );
        }
    }

    private int readPort() {

        String portText = getParameters().getRaw().isEmpty()
                ? String.valueOf(DEFAULT_PORT)
                : getParameters().getRaw().getFirst();

        try {
            int port = Integer.parseInt(portText);

            if (port < 1 || port > 65535) {
                throw new NumberFormatException();
            }

            return port;

        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Invalid server port: " + portText
                            + ". Expected a number from 1 to 65535."
            );
        }
    }

    private void showStartupError(Stage stage, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(stage);
        alert.setTitle("CrisisSync Server");
        alert.setHeaderText("Server startup failed");
        alert.setContentText(message);
        alert.showAndWait();

        Platform.exit();
    }

    private VBox createView() {

        Label title = new Label(
                "CrisisSync - Server Monitor"
        );

        title.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #1e3a5f;"
        );

        Label mode = new Label(
                "LIVE NETWORK MODE - MySQL Server"
        );

        mode.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #16a34a;"
        );

        HBox statistics = new HBox(
                15,
                createStatCard("Server Status", serverStatus),
                createStatCard("Connected Clients", connectedCount),
                createStatCard("Server Port", portLabel),
                createStatCard("Database", databaseStatus)
        );

        statistics.setAlignment(Pos.CENTER);

        configureClientTable();

        Label clientsTitle = new Label("Connected Clients");

        clientsTitle.setStyle(
                "-fx-font-size: 19px;" +
                        "-fx-font-weight: bold;"
        );

        Label logTitle = new Label("Concurrency & Audit Log");

        logTitle.setStyle(
                "-fx-font-size: 19px;" +
                        "-fx-font-weight: bold;"
        );

        auditLog.setEditable(false);
        auditLog.setWrapText(true);
        auditLog.setPrefHeight(200);

        auditLog.setStyle(
                "-fx-font-family: Consolas;" +
                        "-fx-font-size: 13px;" +
                        "-fx-control-inner-background: #111827;" +
                        "-fx-text-fill: #e2e8f0;"
        );

        VBox root = new VBox(
                15,
                title,
                mode,
                statistics,
                clientsTitle,
                clientTable,
                logTitle,
                auditLog
        );

        root.setPadding(new Insets(25));

        root.setStyle(
                "-fx-background-color: #f4f7fb;"
        );

        VBox.setVgrow(clientTable, Priority.ALWAYS);

        return root;
    }

    private VBox createStatCard(
            String title,
            Label value
    ) {

        Label name = new Label(title);

        name.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: #64748b;"
        );

        value.setStyle(
                "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #1e3a5f;"
        );

        VBox card = new VBox(10, name, value);

        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-border-color: #dbe3ed;" +
                        "-fx-border-radius: 10px;"
        );

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    private void configureClientTable() {

        clientTable.getColumns().add(
                createColumn(
                        "Client ID",
                        ServerMonitorControl.ClientInfo::clientId,
                        150
                )
        );

        clientTable.getColumns().add(
                createColumn(
                        "IP Address",
                        ServerMonitorControl.ClientInfo::ipAddress,
                        220
                )
        );

        clientTable.getColumns().add(
                createColumn(
                        "Host Name",
                        ServerMonitorControl.ClientInfo::hostName,
                        220
                )
        );

        TableColumn<ServerMonitorControl.ClientInfo, String>
                statusColumn = createColumn(
                "Connection Status",
                client -> client.status().name(),
                220
        );

        statusColumn.setCellFactory(column ->
                new TableCell<>() {

                    @Override
                    protected void updateItem(
                            String status,
                            boolean empty
                    ) {

                        super.updateItem(status, empty);

                        if (empty || status == null) {

                            setText(null);
                            setStyle("");
                            return;
                        }

                        setText(status);

                        setStyle(
                                "-fx-font-weight: bold;" +
                                        "-fx-text-fill: " +
                                        ("CONNECTED".equals(status)
                                                ? "#16a34a;"
                                                : "#dc2626;")
                        );
                    }
                }
        );

        clientTable.getColumns().add(statusColumn);

        clientTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        clientTable.setPlaceholder(
                new Label("No clients connected")
        );
    }

    private void startRefreshTimer() {

        refreshTimer = new Timeline(
                new KeyFrame(
                        Duration.millis(500),
                        event -> refreshMonitor()
                )
        );

        refreshTimer.setCycleCount(Timeline.INDEFINITE);

        refreshMonitor();

        refreshTimer.play();
    }

    private void refreshMonitor() {

        if (monitorControl == null) {
            return;
        }

        List<ServerMonitorControl.ClientInfo> snapshot =
                monitorControl.getClients();

        if (!clients.equals(snapshot)) {

            clients.setAll(snapshot);
        }

        long count = snapshot.stream()
                .filter(client ->
                        client.status()
                                == ServerMonitorControl
                                .ConnectionStatus.CONNECTED)
                .count();

        connectedCount.setText(
                String.valueOf(count)
        );

        List<String> logs =
                monitorControl.getAuditLog();

        if (!logs.equals(previousLogs)) {

            auditLog.setText(
                    String.join(
                            System.lineSeparator(),
                            logs
                    )
            );

            auditLog.positionCaret(
                    auditLog.getLength()
            );

            previousLogs = logs;
        }
    }

    private void startDatabaseChecker() {

        databaseChecker =
                Executors.newSingleThreadScheduledExecutor(task -> {

                    Thread thread = new Thread(
                            task,
                            "Database-Health-Check"
                    );

                    thread.setDaemon(true);

                    return thread;
                });

        databaseChecker.scheduleWithFixedDelay(
                this::checkDatabaseConnection,
                0,
                3,
                TimeUnit.SECONDS
        );
    }

    private void checkDatabaseConnection() {

        boolean connected;

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connected = connection.isValid(2);

        } catch (Exception exception) {

            connected = false;
        }

        boolean result = connected;

        Platform.runLater(() ->
                setDatabaseStatus(result)
        );
    }

    private void setServerStatus(boolean running) {

        serverStatus.setText(
                running ? "RUNNING" : "STOPPED"
        );

        setStatusColor(serverStatus, running);
    }

    private void setDatabaseStatus(boolean connected) {

        databaseStatus.setText(
                connected ? "CONNECTED" : "DISCONNECTED"
        );

        setStatusColor(databaseStatus, connected);
    }

    private void setStatusColor(
            Label label,
            boolean active
    ) {

        label.setStyle(
                "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " +
                        (active ? "#16a34a;" : "#dc2626;")
        );
    }

    private <T>
    TableColumn<ServerMonitorControl.ClientInfo, T> createColumn(
            String title,
            Function<ServerMonitorControl.ClientInfo, T> getter,
            double width
    ) {

        TableColumn<ServerMonitorControl.ClientInfo, T> column =
                new TableColumn<>(title);

        column.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        getter.apply(data.getValue())
                )
        );

        column.setPrefWidth(width);

        return column;
    }

    @Override
    public void stop() throws Exception {

        if (refreshTimer != null) {

            refreshTimer.stop();
        }

        if (databaseChecker != null) {

            databaseChecker.shutdownNow();
        }

        if (server != null) {

            server.close();
        }
    }

    public static void main(String[] args) {

        launch(args);
    }
}
