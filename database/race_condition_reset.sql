UPDATE crisissync_proto.Equipment
SET status = 'Available',
    current_station_id = 1,
    last_status_update = NOW(),
    version = version + 1
WHERE equipment_id = 101;