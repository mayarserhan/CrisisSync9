package com.crisissync.common.protocol;

import com.crisissync.common.entity.EquipmentStatus;
import java.io.Serializable;

public record EquipmentUpdateRequest(
        int equipmentId,
        EquipmentStatus newStatus,
        int newStationId,
        int expectedVersion
) implements Serializable {

    private static final long serialVersionUID = 1L;
}
