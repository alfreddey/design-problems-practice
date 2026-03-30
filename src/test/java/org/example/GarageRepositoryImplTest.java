package org.example;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.example.model.Vehicle;
import org.example.repository.GarageRepositoryImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GarageRepositoryImplTest {

    private GarageRepositoryImpl repository;
    private Map<Long, Vehicle> garage;

    @BeforeEach
    void setUp() {
        garage = new HashMap<>();
        repository = new GarageRepositoryImpl(garage);
    }

    @Test
    void save_createsVehicleInGarage() {
        Vehicle vehicle = new Vehicle(1L, 10L);
        repository.save(vehicle);
        assertTrue(repository.exists(1L));
    }

    @Test
    void exists_returnsTrue_whenVehicleExists() {
        repository.save(new Vehicle(1L, 10L));
        assertTrue(repository.exists(1L));
    }

    @Test
    void exists_returnsFalse_whenVehicleDoesNotExist() {
        assertFalse(repository.exists(999L));
    }

    @Test
    void findById_returnsVehicle_whenExists() {
        repository.save(new Vehicle(1L, 10L));
        Optional<Vehicle> result = repository.findById(1L);
        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    @Test
    void findById_returnsEmpty_whenNotExists() {
        Optional<Vehicle> result = repository.findById(999L);
        assertFalse(result.isPresent());
    }

    @Test
    void findBySlotId_returnsVehicle_whenSlotOccupied() {
        repository.save(new Vehicle(1L, 10L));
        Optional<Vehicle> result = repository.findBySlotId(10L);
        assertTrue(result.isPresent());
    }

    @Test
    void findBySlotId_returnsEmpty_whenSlotNotOccupied() {
        Optional<Vehicle> result = repository.findBySlotId(999L);
        assertFalse(result.isPresent());
    }

    @Test
    void deleteById_returnsTrue_andRemovesVehicle_whenExists() {
        repository.save(new Vehicle(1L, 10L));
        boolean result = repository.deleteById(1L);
        assertTrue(result);
        assertFalse(repository.exists(1L));
    }

    @Test
    void deleteById_returnsFalse_whenNotExists() {
        boolean result = repository.deleteById(999L);
        assertFalse(result);
    }
}
