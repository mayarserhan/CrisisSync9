
package com.crisissync.client.boundary;

import com.crisissync.client.control.CrisisSyncClient;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {

    private Stage mainStage;
    private Scene connectionScene;

    private CrisisSyncClient client;

    private NetworkEquipmentDashboard networkDashboard;

    private final TextField ipField =
            new TextField();

    private final TextField portField =
            new TextField();

    private final Label statusLabel =
            new Label("Disconnected");

    private final Button connectButton =
            new Button("Connect");

    private final Button mockButton =
            new Button("Continue in Mock Mode");

    @Override
    public void start(Stage stage) {

        mainStage = stage;

        Label title = new Label("CrisisSync");

        title.setStyle(
                "-fx-font-size: 32px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #1e3a5f;"
        );

        Label subtitle = new Label(
                "Emergency Resource Management"
        );

        ipField.setPromptText(
                "Enter server IP address"
        );

        ipField.setMaxWidth(300);

        portField.setPromptText(
                "Enter server port"
        );

        portField.setMaxWidth(300);

        configureButton(connectButton, "#2563eb");
        configureButton(mockButton, "#475569");

        setStatus("Disconnected", "#dc2626");

        connectButton.setOnAction(
                event -> connectToServer()
        );

        mockButton.setOnAction(event -> {

            EquipmentDashboard dashboard =
                    new EquipmentDashboard();

            stage.setResizable(true);

            dashboard.show(stage);

            stage.centerOnScreen();
        });

        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(420);

        VBox root = new VBox(
                14,
                title,
                subtitle,
                new Label("Server IP Address"),
                ipField,
                new Label("Server Port"),
                portField,
                connectButton,
                statusLabel,
                new Separator(),
                mockButton
        );

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        root.setStyle(
                "-fx-background-color: #f4f7fb;"
        );

        connectionScene =
                new Scene(root, 500, 500);

        showConnectionScreen();
    }

    private void showConnectionScreen() {

        mainStage.setTitle(
                "CrisisSync - Client Connection"
        );

        mainStage.setResizable(true);

        mainStage.setScene(connectionScene);

        mainStage.sizeToScene();

        mainStage.setResizable(false);

        mainStage.show();
        mainStage.centerOnScreen();
    }

    private void connectToServer() {

        String ip = ipField.getText().trim();

        String portText =
                portField.getText().trim();

        if (ip.isEmpty() || portText.isEmpty()) {

            setStatus(
                    "Please enter IP and port.",
                    "#dc2626"
            );

            return;
        }

        int port;

        try {

            port = Integer.parseInt(portText);

            if (port < 1 || port > 65535) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            setStatus(
                    "Invalid port number.",
                    "#dc2626"
            );

            return;
        }

        setConnectionFormDisabled(true);

        setStatus(
                "Connecting to server...",
                "#d97706"
        );

        CrisisSyncClient newClient =
                new CrisisSyncClient(ip, port);

        client = newClient;

        newClient.registerDisconnectListener(
                message -> {

                    if (client == newClient) {

                        returnToConnection(
                                message,
                                "#dc2626"
                        );
                    }
                }
        );

        newClient.connectAsync()
                .whenComplete((result, error) ->

                        Platform.runLater(() -> {

                            if (client != newClient) {
                                return;
                            }

                            if (error != null) {

                                Throwable cause =
                                        error.getCause() != null
                                                ? error.getCause()
                                                : error;

                                returnToConnection(
                                        "Connection failed: " +
                                                cause.getMessage(),
                                        "#dc2626"
                                );

                                return;
                            }

                            if (!newClient.isServerConnected()) {

                                returnToConnection(
                                        "Connection was closed.",
                                        "#dc2626"
                                );

                                return;
                            }

                            networkDashboard =
                                    new NetworkEquipmentDashboard(
                                            newClient
                                    );

                            networkDashboard.show(
                                    mainStage,
                                    this::disconnectFromServer
                            );
                        })
                );
    }

    private void disconnectFromServer() {

        CrisisSyncClient currentClient = client;

        if (currentClient == null) {
            return;
        }

        if (networkDashboard != null) {

            networkDashboard.deactivate();
        }

        client = null;
        networkDashboard = null;

        showConnectionScreen();

        setConnectionFormDisabled(true);

        setStatus(
                "Disconnecting...",
                "#d97706"
        );

        currentClient.disconnectAsync()
                .whenComplete((result, error) ->

                        Platform.runLater(() -> {

                            setConnectionFormDisabled(false);

                            setStatus(
                                    error == null
                                            ? "Disconnected"
                                            : "Disconnection error",
                                    "#dc2626"
                            );
                        })
                );
    }

    private void returnToConnection(
            String message,
            String color
    ) {

        if (networkDashboard != null) {

            networkDashboard.deactivate();
        }

        networkDashboard = null;
        client = null;

        showConnectionScreen();

        setConnectionFormDisabled(false);

        setStatus(message, color);
    }

    private void setConnectionFormDisabled(
            boolean disabled
    ) {

        connectButton.setDisable(disabled);
        mockButton.setDisable(disabled);

        ipField.setDisable(disabled);
        portField.setDisable(disabled);
    }

    private void configureButton(
            Button button,
            String color
    ) {

        button.setMaxWidth(300);

        button.setStyle(
                "-fx-background-color: " + color + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-padding: 10px;" +
                        "-fx-cursor: hand;"
        );
    }

    private void setStatus(
            String message,
            String color
    ) {

        statusLabel.setText(message);

        statusLabel.setStyle(
                "-fx-text-fill: " + color + ";" +
                        "-fx-font-weight: bold;"
        );
    }

    @Override
    public void stop() {

        if (networkDashboard != null) {

            networkDashboard.deactivate();
        }

        if (client != null) {

            CrisisSyncClient currentClient = client;

            client = null;

            currentClient.disconnectAsync();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
