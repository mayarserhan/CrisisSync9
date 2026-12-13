
package com.crisissync.client.boundary;

import com.crisissync.client.control.MockEquipmentControl;
import com.crisissync.client.control.MockEquipmentControl.EquipmentRow;
import com.crisissync.client.control.MockEquipmentControl.UpdateResult;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.function.Function;

public class EquipmentDashboard {

    private final MockEquipmentControl control =
            new MockEquipmentControl();

    private final TableView<EquipmentRow> table =
            new TableView<>();

    private final Label selectedEquipment =
            new Label("No equipment selected");

    private final ComboBox<String> statusBox =
            new ComboBox<>();

    private final TextField stationField =
            new TextField();

    private final Label feedbackLabel =
            new Label();

    private final Label broadcastLabel =
            new Label("Waiting for updates...");

    private final Button updateButton =
            new Button("Update Equipment");

    private final Button simulateButton =
            new Button("Simulate External Update");

    private EquipmentRow editingSnapshot;

    private boolean applyingBroadcast = false;

    public void show(Stage stage) {

        Label title = new Label(
                "CrisisSync - Equipment Dashboard"
        );

        title.setStyle(
                "-fx-font-size: 26px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #1e3a5f;"
        );

        Label connectionStatus =
                new Label("MOCK MODE - Offline");

        connectionStatus.setStyle(
                "-fx-text-fill: #d97706;" +
                        "-fx-font-weight: bold;"
        );

        configureTable();
        configureForm();

        table.setItems(
                FXCollections.observableArrayList(
                        control.getEquipment()
                )
        );

        control.setBroadcastListener(
                this::applyBroadcast
        );

        Label formTitle =
                new Label("Update Equipment");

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

        VBox updateForm = new VBox(
                12,
                formTitle,
                selectedEquipment,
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
                "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;"
        );

        broadcastLabel.setWrapText(true);
        feedbackLabel.setWrapText(true);

        VBox broadcastPanel = new VBox(
                10,
                broadcastTitle,
                broadcastLabel,
                simulateButton
        );

        broadcastPanel.setPadding(new Insets(15));

        broadcastPanel.setStyle(
                "-fx-background-color: #eaf2ff;" +
                        "-fx-background-radius: 10px;"
        );

        VBox root = new VBox(
                15,
                title,
                connectionStatus,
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
        stage.setScene(new Scene(root, 1100, 800));
        stage.show();
    }

    private void configureTable() {

        table.getColumns().add(
                createColumn("ID",
                        EquipmentRow::id, 65));

        table.getColumns().add(
                createColumn("Equipment Type",
                        EquipmentRow::type, 180));

        table.getColumns().add(
                createColumn("Status",
                        EquipmentRow::status, 125));

        table.getColumns().add(
                createColumn("Station ID",
                        EquipmentRow::stationId, 90));

        table.getColumns().add(
                createColumn("Engine Hours",
                        EquipmentRow::engineHours, 110));

        table.getColumns().add(
                createColumn("Last Update",
                        EquipmentRow::lastUpdate, 180));

        table.getColumns().add(
                createColumn("Version",
                        EquipmentRow::version, 75));

        table.setPlaceholder(
                new Label("No equipment available")
        );

        table.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, selected) -> {

                    if (!applyingBroadcast) {
                        selectEquipment(selected);
                    }
                });
    }

    private void configureForm() {

        statusBox.getItems().addAll(
                "Available",
                "Reserved",
                "OutOfService"
        );

        statusBox.setPromptText("Select status");
        statusBox.setPrefWidth(200);

        stationField.setPromptText("Enter station ID");
        stationField.setPrefWidth(180);

        updateButton.setDisable(true);
        simulateButton.setDisable(true);

        updateButton.setStyle(
                "-fx-background-color: #2563eb;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 10px 20px;" +
                        "-fx-cursor: hand;"
        );

        simulateButton.setStyle(
                "-fx-background-color: #475569;" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 10px 15px;" +
                        "-fx-cursor: hand;"
        );

        updateButton.setOnAction(
                event -> updateEquipment()
        );

        simulateButton.setOnAction(
                event -> simulateExternalUpdate()
        );
    }

    private void selectEquipment(EquipmentRow selected) {

        editingSnapshot = selected;

        if (selected == null) {

            selectedEquipment.setText(
                    "No equipment selected"
            );

            statusBox.setValue(null);
            stationField.clear();

            updateButton.setDisable(true);
            simulateButton.setDisable(true);

        } else {

            selectedEquipment.setText(
                    "Selected Equipment: " +
                            selected.id() + " - " +
                            selected.type() +
                            " | Editing Version: " +
                            selected.version()
            );

            statusBox.setValue(selected.status());

            stationField.setText(
                    String.valueOf(selected.stationId())
            );

            updateButton.setDisable(false);
            simulateButton.setDisable(false);
        }

        feedbackLabel.setText("");
    }

    private void updateEquipment() {

        if (editingSnapshot == null) {

            showError("Please select equipment.");
            return;
        }

        int stationId;

        try {

            stationId = Integer.parseInt(
                    stationField.getText().trim()
            );

        } catch (NumberFormatException e) {

            showError(
                    "Station ID must be a positive integer."
            );

            return;
        }

        UpdateResult result = control.updateEquipment(
                editingSnapshot.id(),
                statusBox.getValue(),
                stationId,
                editingSnapshot.version()
        );

        switch (result.type()) {

            case SUCCESS -> {

                selectEquipment(
                        control.findEquipment(
                                editingSnapshot.id()
                        )
                );

                showSuccess(result.message());
            }

            case CONFLICT ->
                    showConflict(result.message());

            case ERROR ->
                    showError(result.message());
        }
    }

    private void simulateExternalUpdate() {

        if (editingSnapshot == null) {

            showError("Please select equipment.");
            return;
        }

        UpdateResult result =
                control.simulateExternalUpdate(
                        editingSnapshot.id()
                );

        if (result.type() ==
                MockEquipmentControl.ResultType.SUCCESS) {

            showWarning(result.message());

        } else {

            showError(result.message());
        }
    }

    private void applyBroadcast(EquipmentRow updated) {

        applyingBroadcast = true;

        try {

            for (int i = 0;
                 i < table.getItems().size(); i++) {

                EquipmentRow item =
                        table.getItems().get(i);

                if (item.id() == updated.id()) {

                    table.getItems().set(i, updated);

                    if (editingSnapshot != null
                            && editingSnapshot.id()
                            == updated.id()) {

                        table.getSelectionModel()
                                .clearSelection();

                        table.getSelectionModel()
                                .select(updated);
                    }

                    break;
                }
            }

        } finally {

            applyingBroadcast = false;
        }

        broadcastLabel.setText(
                "[MOCK BROADCAST] Equipment " +
                        updated.id() +
                        " | Status: " + updated.status() +
                        " | Station: " + updated.stationId() +
                        " | Version: " + updated.version()
        );

        broadcastLabel.setStyle(
                "-fx-text-fill: #2563eb;" +
                        "-fx-font-weight: bold;"
        );
    }

    private void showConflict(String message) {

        Alert alert =
                new Alert(Alert.AlertType.WARNING);

        alert.setTitle("Conflict Alert");

        alert.setHeaderText(
                "Equipment Update Conflict"
        );

        alert.setContentText(message);

        alert.showAndWait();

        if (editingSnapshot != null) {

            selectEquipment(
                    control.findEquipment(
                            editingSnapshot.id()
                    )
            );
        }

        showError("CONFLICT: " + message);
    }

    private void showSuccess(String message) {

        feedbackLabel.setText(message);

        feedbackLabel.setStyle(
                "-fx-text-fill: #16a34a;" +
                        "-fx-font-weight: bold;"
        );
    }

    private void showError(String message) {

        feedbackLabel.setText(message);

        feedbackLabel.setStyle(
                "-fx-text-fill: #dc2626;" +
                        "-fx-font-weight: bold;"
        );
    }

    private void showWarning(String message) {

        feedbackLabel.setText(message);

        feedbackLabel.setStyle(
                "-fx-text-fill: #d97706;" +
                        "-fx-font-weight: bold;"
        );
    }

    private <T> TableColumn<EquipmentRow, T> createColumn(
            String title,
            Function<EquipmentRow, T> getter,
            double width
    ) {

        TableColumn<EquipmentRow, T> column =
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
