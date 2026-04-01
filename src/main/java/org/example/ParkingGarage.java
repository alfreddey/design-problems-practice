package org.example;

import org.example.enums.VehicleType;
import org.example.event.ParkEvent;
import org.example.model.Vehicle;
import org.example.repository.GarageRepositoryImpl;
import org.example.service.*;
import org.example.util.EventStore;
import org.example.util.EventStoreImpl;

import java.util.Collection;
import java.util.HashMap;

public class ParkingGarage {
    private final GarageSystem garageSystem;
    private final ParkingFeeCalculator parkingFeeCalculator;
    private EventStore<ParkingGarage> eventStore;

    public ParkingGarage(GarageSystem garageSystem, ParkingFeeCalculator parkingFeeCalculator, EventStore<ParkingGarage> eventStore) {
        this.garageSystem = garageSystem;
        this.parkingFeeCalculator = parkingFeeCalculator;
        this.eventStore = eventStore;
    }

    public ParkingGarage(GarageSystem garageSystem) {
        this(garageSystem, new ParkingFeeCalculatorImpl());
    }

    public ParkingGarage(GarageSystem garageSystem, ParkingFeeCalculator parkingFeeCalculator) {
        this.garageSystem = garageSystem;
        this.parkingFeeCalculator = parkingFeeCalculator;
    }

    public ParkingGarage() {
        this(new InMemoryGarageSystemImpl(), new ParkingFeeCalculatorImpl(), new EventStoreImpl<>());
    }

    public boolean park(Long vehicleId, Long slotId) {
        if (garageSystem.isParked(vehicleId) || garageSystem.isOccupied(slotId)) {
            return false;
        }

        garageSystem.assignVehicle(vehicleId, slotId);
        return true;
    }

    public boolean park(Long vehicleId, Long slotId, VehicleType vehicleType) {
        if (garageSystem.isParked(vehicleId) || garageSystem.isOccupied(slotId)) {
            return false;
        }

        var vehicle = Vehicle.toBuilder()
                .id(vehicleId)
                .slotId(slotId)
                .type(vehicleType)
                .build();

        garageSystem.assignVehicle(vehicle);
        return true;
    }

    public boolean unpark(Long vehicleId) {
        if (!garageSystem.isParked(vehicleId)) {
            return false;
        }

        garageSystem.removeVehicle(vehicleId);
        return true;
    }

    public Long getSlotId(Long vehicleId) {
         var vehicle = garageSystem.getById(vehicleId);
         if (vehicle.isEmpty()) return -1L;
         return vehicle.get().getSlotId();
    }

    public String getVehiclesBySlotRange(Long start, Long end) {
        var vehicles = garageSystem.getAll();

        var vehiclesInRange = vehicles.stream()
                .filter(vehicle -> start <= vehicle.getSlotId() && vehicle.getSlotId() <= end)
                .map(vehicle -> vehicle.getId().toString())
                .sorted()
                .toList();

        return String.join(", ", vehiclesInRange);
    }

    public Integer getOccupiedCount() {
        return garageSystem.getAll().size();
    }

    public boolean isOccupied(Long slotId) {
        return garageSystem.isOccupied(slotId);
    }

    public Collection<Vehicle> getAll() {
        return garageSystem.getAll();
    }

    public Long calculateFee(Long vehicleId, int hours) {
        var vehicle = garageSystem.getById(vehicleId);

        if (vehicle.isEmpty()) {
            return 0L;
        }

        return parkingFeeCalculator.calculateFee(vehicle.get().getType(), hours);
    }

    public boolean parkAt(int timestamp, Long vehicleId, Long slotId, VehicleType vehicleType) {
        if (garageSystem.isParked(vehicleId) || garageSystem.isOccupied(slotId)) {
            return false;
        }
        var event = new ParkEvent<>(timestamp, vehicleId, slotId, vehicleType);
        boolean added = eventStore.addEvent(event);
        if (added) {
            event.apply(this);
        }
        return added;
    }

    public ParkingGarage rollback(int timestamp) {
        GarageSystem newGarageSystem = new InMemoryGarageSystemImpl(new GarageRepositoryImpl(new HashMap<>()));
        ParkingGarage restored = new ParkingGarage(newGarageSystem, parkingFeeCalculator, eventStore);
        return eventStore.getStateAt(timestamp, restored);
    }
}
