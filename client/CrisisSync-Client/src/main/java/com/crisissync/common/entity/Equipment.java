package com.crisissync.common.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

public record Equipment(
        int equipmentId,
        EquipmentType equipmentType,
        EquipmentStatus status,
        int currentStationId,
        int engineHours,
        LocalDateTime lastStatusUpdate,
        int version
) implements Serializable {

    private static final long serialVersionUID = 1L;
}
