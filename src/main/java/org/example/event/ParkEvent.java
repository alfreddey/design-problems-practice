package org.example.event;

import org.example.ParkingGarage;
import org.example.enums.VehicleType;

public class ParkEvent<T extends ParkingGarage> implements Event<T> {
    private final int timestamp;
    private final Long vehicleId;
    private final Long slotId;
    private final VehicleType vehicleType;

    public ParkEvent(int timestamp, Long vehicleId, Long slotId, VehicleType vehicleType) {
        this.timestamp = timestamp;
        this.vehicleId = vehicleId;
        this.slotId = slotId;
        this.vehicleType = vehicleType;
    }

    @Override
    public int getTimestamp() {
        return this.timestamp;
    }

    @Override
    public void apply(T entity) {
        entity.park(vehicleId, slotId, vehicleType);
    }
}
