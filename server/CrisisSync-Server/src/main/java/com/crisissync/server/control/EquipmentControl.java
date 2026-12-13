package com.crisissync.server.control;

import com.crisissync.common.entity.Equipment;
import com.crisissync.common.protocol.EquipmentUpdateRequest;
import com.crisissync.server.dao.EquipmentDAO;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class EquipmentControl {

    private final EquipmentDAO equipmentDAO =
            new EquipmentDAO();

    public List<Equipment> getAllEquipment()
            throws SQLException {

        return equipmentDAO.findAll();
    }

    public Optional<Equipment> updateEquipment(
            EquipmentUpdateRequest request
    ) throws SQLException {

        return equipmentDAO.tryUpdateAndGet(
                request.equipmentId(),
                request.newStatus(),
                request.newStationId(),
                request.expectedVersion()
        );
    }
}
