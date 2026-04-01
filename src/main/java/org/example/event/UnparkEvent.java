package org.example.event;

import org.example.ParkingGarage;

public class UnparkEvent<T extends ParkingGarage> implements Event<T> {
    private final int timestamp;
    private final Long vehicleId;

    public UnparkEvent(int timestamp, Long vehicleId) {
        this.timestamp = timestamp;
        this.vehicleId = vehicleId;
    }

    @Override
    public int getTimestamp() {
        return this.timestamp;
    }

    @Override
    public void apply(T entity) {
        entity.unpark(vehicleId);
    }
}
