package com.crisissync.server.dao;

import com.crisissync.common.entity.Equipment;
import com.crisissync.common.entity.EquipmentStatus;
import com.crisissync.common.entity.EquipmentType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EquipmentDAO {

    public List<Equipment> findAll() throws SQLException {

        String sql = """
                SELECT equipment_id, equipment_type, status,
                       current_station_id, engine_hours,
                       last_status_update, version
                FROM Equipment
                ORDER BY equipment_id
                """;

        List<Equipment> equipmentList = new ArrayList<>();

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                equipmentList.add(mapEquipment(result));
            }
        }

        return equipmentList;
    }


    public Optional<Equipment> findById(int equipmentId)
            throws SQLException {

        String sql = """
            SELECT * FROM Equipment
            WHERE equipment_id = ?
            """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, equipmentId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapEquipment(result));
                }

                return Optional.empty();
            }
        }
    }


    private Equipment mapEquipment(ResultSet result)
            throws SQLException {

        return new Equipment(
                result.getInt("equipment_id"),
                EquipmentType.valueOf(
                        result.getString("equipment_type")),
                EquipmentStatus.valueOf(
                        result.getString("status")),
                result.getInt("current_station_id"),
                result.getInt("engine_hours"),
                result.getTimestamp("last_status_update")
                        .toLocalDateTime(),
                result.getInt("version")
        );
    }



    public boolean tryUpdate(
            int equipmentId,
            EquipmentStatus newStatus,
            int newStationId,
            int expectedVersion
    ) throws SQLException {

        return tryUpdateAndGet(
                equipmentId,
                newStatus,
                newStationId,
                expectedVersion
        ).isPresent();
    }

    public Optional<Equipment> tryUpdateAndGet(
            int equipmentId,
            EquipmentStatus newStatus,
            int newStationId,
            int expectedVersion
    ) throws SQLException {

        String sql = """
            UPDATE Equipment
            SET status = ?,
                current_station_id = ?,
                last_status_update = NOW(),
                version = version + 1
            WHERE equipment_id = ?
              AND version = ?
            """;

        if (newStatus == EquipmentStatus.Reserved) {
            sql += " AND status = 'Available'";
        }

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                int affectedRows;

                try (PreparedStatement statement =
                             connection.prepareStatement(sql)) {

                    statement.setString(1, newStatus.name());
                    statement.setInt(2, newStationId);
                    statement.setInt(3, equipmentId);
                    statement.setInt(4, expectedVersion);

                    affectedRows = statement.executeUpdate();
                }

                if (affectedRows == 0) {
                    connection.rollback();
                    return Optional.empty();
                }

                Equipment updatedEquipment;

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     "SELECT * FROM Equipment "
                                             + "WHERE equipment_id = ?")) {

                    statement.setInt(1, equipmentId);

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException(
                                    "Updated equipment not found");
                        }

                        updatedEquipment = mapEquipment(result);
                    }
                }

                connection.commit();

                return Optional.of(updatedEquipment);

            } catch (SQLException | RuntimeException e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }


}
