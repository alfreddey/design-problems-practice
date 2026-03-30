package org.example;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;

import org.example.model.Vehicle;
import org.example.repository.GarageRepository;
import org.example.repository.GarageRepositoryImpl;
import org.example.service.InMemoryGarageSystemImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ParkingGarageTest {

    private ParkingGarage parkingGarage;
    private GarageRepository garageRepository;
    private InMemoryGarageSystemImpl garageSystem;

    @BeforeEach
    void setUp() {
        Map<Long, Vehicle> garage = new HashMap<>();
        garageRepository = new GarageRepositoryImpl(garage);
        garageSystem = new InMemoryGarageSystemImpl(garageRepository);
        parkingGarage = new ParkingGarage(garageSystem);
    }

    @Test
    void park_returnsTrue_whenVehicleNotParkedAndSlotNotOccupied() {
        boolean result = parkingGarage.park(1L, 10L);
        assertTrue(result);
        assertTrue(garageSystem.isParked(1L));
        assertTrue(garageSystem.isOccupied(10L));
    }

    @Test
    void park_returnsFalse_whenVehicleAlreadyParked() {
        garageSystem.assignVehicle(1L, 10L);
        boolean result = parkingGarage.park(1L, 20L);
        assertFalse(result);
    }

    @Test
    void park_returnsFalse_whenSlotAlreadyOccupied() {
        garageSystem.assignVehicle(2L, 10L);
        boolean result = parkingGarage.park(1L, 10L);
        assertFalse(result);
    }

    @Test
    void park_returnsFalse_whenVehicleParkedAndSlotOccupied() {
        garageSystem.assignVehicle(1L, 10L);
        boolean result = parkingGarage.park(1L, 10L);
        assertFalse(result);
    }

    @Test
    void unpark_returnsTrue_whenVehicleIsParked() {
        garageSystem.assignVehicle(1L, 10L);
        boolean result = parkingGarage.unpark(1L);
        assertTrue(result);
        assertFalse(garageSystem.isParked(1L));
        assertFalse(garageSystem.isOccupied(10L));
    }

    @Test
    void unpark_returnsFalse_whenVehicleNotParked() {
        boolean result = parkingGarage.unpark(999L);
        assertFalse(result);
    }

    @Test
    void getSlotId_returnsSlotId_whenVehicleIsParked() {
        garageSystem.assignVehicle(1L, 10L);
        Long result = parkingGarage.getSlotId(1L);
        assertEquals(10L, result);
    }

    @Test
    void getSlotId_returnsNegativeOne_whenVehicleNotParked() {
        Long result = parkingGarage.getSlotId(999L);
        assertEquals(-1L, result);
    }

    @Test
    void getVehiclesBySlotRange_returnsVehiclesInRange_whenVehiclesExist() {
        garageSystem.assignVehicle(1L, 10L);
        garageSystem.assignVehicle(2L, 15L);
        garageSystem.assignVehicle(3L, 20L);

        String result = parkingGarage.getVehiclesBySlotRange(10L, 15L);
        assertTrue(result.contains("1"));
        assertTrue(result.contains("2"));
        assertFalse(result.contains("3"));
    }

    @Test
    void getVehiclesBySlotRange_returnsEmpty_whenNoVehiclesInRange() {
        garageSystem.assignVehicle(1L, 50L);
        garageSystem.assignVehicle(2L, 60L);

        String result = parkingGarage.getVehiclesBySlotRange(10L, 15L);
        assertEquals("", result);
    }

    @Test
    void getVehiclesBySlotRange_returnsAll_whenRangeIncludesAllVehicles() {
        garageSystem.assignVehicle(1L, 5L);
        garageSystem.assignVehicle(2L, 10L);

        String result = parkingGarage.getVehiclesBySlotRange(1L, 100L);
        assertTrue(result.contains("1"));
        assertTrue(result.contains("2"));
    }
}