package org.example.repository;

import org.example.model.Vehicle;

import java.util.*;

public class GarageRepositoryImpl implements GarageRepository {
    private final Map<Long, Vehicle> garage;

    public GarageRepositoryImpl(Map<Long, Vehicle> garage) {
        this.garage = garage;
    }

    public GarageRepositoryImpl() {
        this(new HashMap<>());
    }

    @Override
    public void save(Vehicle vehicle) {
        garage.put(vehicle.getId(), vehicle);
    }

    @Override
    public boolean exists(Long vehicleId) {
        return garage.containsKey(vehicleId);
    }

    @Override
    public Collection<Vehicle> findAll() {
        return new ArrayList<>(garage.values());
    }

    @Override
    public Optional<Vehicle> findById(Long vehicleId) {
        if (!garage.containsKey(vehicleId)) {
            return Optional.empty();
        }

        return Optional.of(garage.get(vehicleId));
    }

    @Override
    public Optional<Vehicle> findBySlotId(Long slotId) {
        return garage.values().stream().filter(v -> v.getSlotId().equals(slotId)).findFirst();
    }

    @Override
    public boolean deleteById(Long vehicleId) {
        return garage.remove(vehicleId) != null;
    }
}
