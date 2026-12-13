package com.crisissync.server.control;

import com.crisissync.common.entity.Equipment;
import com.crisissync.common.protocol.EquipmentAction;
import com.crisissync.common.protocol.EquipmentUpdateRequest;

import il.ac.braude.ocsfplus.protocol.MessageEnvelope;
import il.ac.braude.ocsfplus.server.EnhancedServer;

import ocsf.server.ConnectionToClient;

import java.net.InetAddress;
import java.sql.SQLException;
import java.util.Optional;

public class CrisisSyncServer extends EnhancedServer {

    private final EquipmentControl equipmentControl =
            new EquipmentControl();

    private final ServerMonitorControl monitorControl =
            new ServerMonitorControl();

    public CrisisSyncServer(int port) {

        super(port);

        registerHandler(
                EquipmentAction.GET_EQUIPMENT,
                this::handleGetEquipment
        );

        registerHandler(
                EquipmentAction.UPDATE_EQUIPMENT,
                this::handleUpdateEquipment
        );
    }

    public ServerMonitorControl getMonitorControl() {
        return monitorControl;
    }

    @Override
    protected void onClientConnected(
            String clientId,
            ConnectionToClient client
    ) {

        InetAddress address = client.getInetAddress();

        String ipAddress = address != null
                ? address.getHostAddress()
                : "Unknown";

        String hostName = address != null
                ? address.getHostName()
                : "Unknown";

        monitorControl.clientConnected(
                clientId,
                ipAddress,
                hostName
        );
    }

    @Override
    protected void onClientDisconnected(
            String clientId,
            ConnectionToClient client,
            String reason
    ) {

        monitorControl.clientDisconnected(
                clientId,
                reason
        );
    }

    private MessageEnvelope handleGetEquipment(
            MessageEnvelope request,
            ConnectionToClient client
    ) throws SQLException {

        String clientId =
                getSessionManager().getClientId(client);

        monitorControl.log(
                "[READ] " + clientId
                        + " | SELECT Equipment"
        );

        return MessageEnvelope.ok(
                request,
                MessageEnvelope.serializableList(
                        equipmentControl.getAllEquipment()
                )
        );
    }

    private MessageEnvelope handleUpdateEquipment(
            MessageEnvelope request,
            ConnectionToClient client
    ) throws SQLException {

        String clientId =
                getSessionManager().getClientId(client);

        if (!(request.getPayload()
                instanceof EquipmentUpdateRequest update)
                || update.newStatus() == null) {

            monitorControl.log(
                    "[BAD REQUEST] " + clientId
            );

            return MessageEnvelope.badRequest(
                    request,
                    "Invalid equipment update request"
            );
        }

        monitorControl.log(String.format(
                "[WRITE REQUEST] %s | Equipment: %d"
                        + " | Status: %s | Station: %d"
                        + " | Expected version: %d",
                clientId,
                update.equipmentId(),
                update.newStatus(),
                update.newStationId(),
                update.expectedVersion()
        ));

        Optional<Equipment> result =
                equipmentControl.updateEquipment(update);

        if (result.isEmpty()) {

            monitorControl.log(String.format(
                    "[CONFLICT] %s | Equipment: %d",
                    clientId,
                    update.equipmentId()
            ));

            return MessageEnvelope.conflict(
                    request,
                    "Equipment is unavailable or has been modified."
            );
        }

        Equipment updatedEquipment = result.get();

        monitorControl.log(String.format(
                "[SUCCESS] %s | UPDATE Equipment: %d"
                        + " | Station: %d | Version: %d",
                clientId,
                updatedEquipment.equipmentId(),
                updatedEquipment.currentStationId(),
                updatedEquipment.version()
        ));

        sendToAllClients(
                MessageEnvelope.push(
                        EquipmentAction.EQUIPMENT_UPDATED,
                        updatedEquipment
                )
        );

        monitorControl.log(
                "[BROADCAST] Equipment "
                        + updatedEquipment.equipmentId()
                        + " | Version: "
                        + updatedEquipment.version()
        );

        return MessageEnvelope.ok(
                request,
                updatedEquipment
        );
    }
}
