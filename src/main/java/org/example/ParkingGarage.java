package org.example;

import org.example.enums.VehicleType;
import org.example.model.Vehicle;
import org.example.service.GarageSystem;
import org.example.service.ParkingFeeCalculator;
import org.example.service.ParkingFeeCalculatorImpl;

public class ParkingGarage {
    private final GarageSystem garageSystem;
    private final ParkingFeeCalculator parkingFeeCalculator;

    public ParkingGarage(GarageSystem garageSystem) {
        this(garageSystem, new ParkingFeeCalculatorImpl());
    }

    public ParkingGarage(GarageSystem garageSystem, ParkingFeeCalculator parkingFeeCalculator) {
        this.garageSystem = garageSystem;
        this.parkingFeeCalculator = parkingFeeCalculator;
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

    public Integer getOccupiedCount() {
        return garageSystem.findAll().size();
    }

    public Long calculateFee(Long vehicleId, int hours) {
        var vehicle = garageSystem.findById(vehicleId);

        if (vehicle.isEmpty()) {
            return 0L;
        }

        return parkingFeeCalculator.calculateFee(vehicle.get().getType(), hours);
    }


}
