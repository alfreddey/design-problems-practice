package org.example;

import org.example.enums.VehicleType;
import org.example.service.GarageSystem;

public class ParkingGarage {
    private final GarageSystem garageSystem;

    public ParkingGarage(GarageSystem garageSystem) {
        this.garageSystem = garageSystem;
    }

    public boolean park(Long vehicleId, Long slotId) {
        if (garageSystem.isParked(vehicleId) || garageSystem.isOccupied(slotId)) {
            return false;
        }

        garageSystem.assignVehicle(vehicleId, slotId);
        return true;
    }

    public boolean park(Long vehicleId, Long slotId, VehicleType vehicleType) {}

    public boolean unpark(Long vehicleId) {
        if (!garageSystem.isParked(vehicleId)) {
            return false;
        }

        garageSystem.removeVehicle(vehicleId);
        return true;
    }

    public Long getSlotId(Long vehicleId) {
         var vehicle = garageSystem.findById(vehicleId);
         if (vehicle.isEmpty()) return -1L;
         return vehicle.get().getSlotId();
    }

    public String getVehiclesBySlotRange(Long start, Long end) {
        var vehicles = garageSystem.findAll();

        var vehiclesInRange = vehicles.stream()
                .filter(vehicle -> start <= vehicle.getSlotId() && vehicle.getSlotId() <= end)
                .map(vehicle -> vehicle.getId().toString())
                .sorted()
                .toList();

        return String.join(", ", vehiclesInRange);
    }

    private Integer getOccupiedCount() {
        return garageSystem.findAll().size();
    }
}
