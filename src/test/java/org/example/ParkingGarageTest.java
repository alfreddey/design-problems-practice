package org.example;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;

import org.example.enums.VehicleType;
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

    @Test
    void park_withVehicleType_returnsTrue_whenValid() {
        boolean result = parkingGarage.park(1L, 10L, VehicleType.CAR);
        assertTrue(result);
        assertTrue(garageSystem.isParked(1L));
        assertTrue(garageSystem.isOccupied(10L));
    }

    @Test
    void park_withVehicleType_returnsFalse_whenVehicleAlreadyParked() {
        garageSystem.assignVehicle(1L, 10L);
        boolean result = parkingGarage.park(1L, 20L, VehicleType.BIKE);
        assertFalse(result);
    }

    @Test
    void park_withVehicleType_returnsFalse_whenSlotOccupied() {
        garageSystem.assignVehicle(2L, 10L);
        boolean result = parkingGarage.park(1L, 10L, VehicleType.TRUCK);
        assertFalse(result);
    }

    @Test
    void park_withVehicleType_setsCorrectType_forBIKE() {
        parkingGarage.park(1L, 10L, VehicleType.BIKE);
        Vehicle vehicle = garageSystem.findById(1L).orElseThrow();
        assertEquals(VehicleType.BIKE, vehicle.getType());
    }

    @Test
    void park_withVehicleType_setsCorrectType_forCAR() {
        parkingGarage.park(1L, 10L, VehicleType.CAR);
        Vehicle vehicle = garageSystem.findById(1L).orElseThrow();
        assertEquals(VehicleType.CAR, vehicle.getType());
    }

    @Test
    void park_withVehicleType_setsCorrectType_forTRUCK() {
        parkingGarage.park(1L, 10L, VehicleType.TRUCK);
        Vehicle vehicle = garageSystem.findById(1L).orElseThrow();
        assertEquals(VehicleType.TRUCK, vehicle.getType());
    }

    @Test
    void calculateFee_returns0_whenVehicleNotParked() {
        Long result = parkingGarage.calculateFee(999L, 2);
        assertEquals(0L, result);
    }

    @Test
    void calculateFee_returnsCorrectFee_whenBikeParks1Hour() {
        parkingGarage.park(1L, 10L, VehicleType.BIKE);
        Long result = parkingGarage.calculateFee(1L, 1);
        assertEquals(1L, result);
    }

    @Test
    void calculateFee_returnsCorrectFee_whenBikeParks3Hours() {
        parkingGarage.park(1L, 10L, VehicleType.BIKE);
        Long result = parkingGarage.calculateFee(1L, 3);
        assertEquals(3L, result);
    }

    @Test
    void calculateFee_returnsCorrectFee_whenCarParks1Hour() {
        parkingGarage.park(1L, 10L, VehicleType.CAR);
        Long result = parkingGarage.calculateFee(1L, 1);
        assertEquals(2L, result);
    }

    @Test
    void calculateFee_returnsCorrectFee_whenCarParks4Hours() {
        parkingGarage.park(1L, 10L, VehicleType.CAR);
        Long result = parkingGarage.calculateFee(1L, 4);
        assertEquals(8L, result);
    }

    @Test
    void calculateFee_returnsCorrectFee_whenTruckParks3Hours() {
        parkingGarage.park(1L, 10L, VehicleType.TRUCK);
        Long result = parkingGarage.calculateFee(1L, 3);
        assertEquals(15L, result);
    }

    @Test
    void calculateFee_returnsCorrectFee_whenTruckParks5Hours() {
        parkingGarage.park(1L, 10L, VehicleType.TRUCK);
        Long result = parkingGarage.calculateFee(1L, 5);
        assertEquals(25L, result);
    }

    @Test
    void calculateFee_returns0_when0Hours() {
        parkingGarage.park(1L, 10L, VehicleType.BIKE);
        Long result = parkingGarage.calculateFee(1L, 0);
        assertEquals(0L, result);
    }
}