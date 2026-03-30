package org.example;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.example.model.Vehicle;
import org.example.repository.GarageRepository;
import org.example.repository.GarageRepositoryImpl;
import org.example.service.InMemoryGarageSystemImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InMemoryGarageSystemImplTest {

    private InMemoryGarageSystemImpl garageSystem;
    private GarageRepository repository;

    @BeforeEach
    void setUp() {
        Map<Long, Vehicle> garage = new HashMap<>();
        repository = new GarageRepositoryImpl(garage);
        garageSystem = new InMemoryGarageSystemImpl(repository);
    }

    @Test
    void isParked_returnsTrue_whenVehicleIsParked() {
        garageSystem.assignVehicle(1L, 10L);
        assertTrue(garageSystem.isParked(1L));
    }

    @Test
    void isParked_returnsFalse_whenVehicleIsNotParked() {
        assertFalse(garageSystem.isParked(999L));
    }

    @Test
    void isOccupied_returnsTrue_whenSlotIsOccupied() {
        garageSystem.assignVehicle(1L, 10L);
        assertTrue(garageSystem.isOccupied(10L));
    }

    @Test
    void isOccupied_returnsFalse_whenSlotIsNotOccupied() {
        assertFalse(garageSystem.isOccupied(999L));
    }

    @Test
    void assignVehicle_parksVehicleInSlot() {
        garageSystem.assignVehicle(1L, 10L);
        assertTrue(garageSystem.isParked(1L));
        assertTrue(garageSystem.isOccupied(10L));
    }

    @Test
    void removeVehicle_returnsTrue_whenVehicleExists() {
        garageSystem.assignVehicle(1L, 10L);
        boolean result = garageSystem.removeVehicle(1L);
        assertTrue(result);
        assertFalse(garageSystem.isParked(1L));
        assertFalse(garageSystem.isOccupied(10L));
    }

    @Test
    void removeVehicle_returnsFalse_whenVehicleDoesNotExist() {
        boolean result = garageSystem.removeVehicle(999L);
        assertFalse(result);
    }

    @Test
    void findById_returnsVehicle_whenExists() {
        garageSystem.assignVehicle(1L, 10L);
        Optional<Vehicle> result = garageSystem.findById(1L);
        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    @Test
    void findById_returnsEmpty_whenNotExists() {
        Optional<Vehicle> result = garageSystem.findById(999L);
        assertFalse(result.isPresent());
    }
}
