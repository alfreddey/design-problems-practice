package org.example.repository;

import org.example.model.Vehicle;

import java.util.Collection;
import java.util.Optional;

public interface GarageRepository {
    void save(Vehicle vehicle);
    boolean exists(Long vehicleId);
    Collection<Vehicle> findAll();
    Optional<Vehicle> findById(Long vehicleId);
    Optional<Vehicle> findBySlotId(Long slotId);
    boolean deleteById(Long vehicleId);
}
