package org.example.service;

import org.example.model.Vehicle;

import java.util.Collection;
import java.util.Optional;

public interface GarageSystem {
    boolean isParked(Long vehicle);
    boolean isOccupied(Long slotId);
    void assignVehicle(Long vehicleId, Long slotId);
    void assignVehicle(Vehicle vehicle);
    boolean removeVehicle(Long vehicleId);
    Optional<Vehicle> findById(Long vehicleId);
    Collection<Vehicle> findAll();
}
