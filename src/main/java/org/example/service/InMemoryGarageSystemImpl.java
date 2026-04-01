package org.example.service;

import org.example.model.Vehicle;
import org.example.repository.GarageRepository;
import org.example.repository.GarageRepositoryImpl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

public class InMemoryGarageSystemImpl implements GarageSystem {
    private final GarageRepository garageRepository;

    public InMemoryGarageSystemImpl(GarageRepository garageRepository) {
        this.garageRepository = garageRepository;
    }

    public InMemoryGarageSystemImpl() {
        this(new GarageRepositoryImpl());
    }

    @Override
    public boolean isParked(Long vehicleId) {
        return garageRepository.exists(vehicleId);
    }

    @Override
    public boolean isOccupied(Long slotId) {
        return garageRepository.findBySlotId(slotId).isPresent();
    }

    @Override
    public void assignVehicle(Long vehicleId, Long slotId) {
        garageRepository.save(new Vehicle(vehicleId, slotId));
    }

    @Override
    public void assignVehicle(Vehicle vehicle) {
        garageRepository.save(vehicle);
    }

    @Override
    public boolean removeVehicle(Long vehicleId) {
        return garageRepository.deleteById(vehicleId);
    }

    @Override
    public Optional<Vehicle> getById(Long vehicleId) {
        return garageRepository.findById(vehicleId);
    }

    @Override
    public Collection<Vehicle> getAll() {
        return new ArrayList<>(garageRepository.findAll());
    }
}
