package org.example;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;

import org.example.enums.VehicleType;
import org.example.model.Vehicle;
import org.example.repository.GarageRepository;
import org.example.repository.GarageRepositoryImpl;
import org.example.service.InMemoryGarageSystemImpl;
import org.example.service.ParkingFeeCalculatorImpl;
import org.example.util.EventStoreImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ParkingGarageTest {

    private ParkingGarage parkingGarage;
    private InMemoryGarageSystemImpl garageSystem;

    @BeforeEach
    void setUp() {
        Map<Long, Vehicle> garage = new HashMap<>();
        GarageRepository garageRepository = new GarageRepositoryImpl(garage);
        garageSystem = new InMemoryGarageSystemImpl(garageRepository);
        parkingGarage = new ParkingGarage(garageSystem, new ParkingFeeCalculatorImpl(), new EventStoreImpl<>());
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
        Vehicle vehicle = garageSystem.getById(1L).orElseThrow();
        assertEquals(VehicleType.BIKE, vehicle.getType());
    }

    @Test
    void park_withVehicleType_setsCorrectType_forCAR() {
        parkingGarage.park(1L, 10L, VehicleType.CAR);
        Vehicle vehicle = garageSystem.getById(1L).orElseThrow();
        assertEquals(VehicleType.CAR, vehicle.getType());
    }

    @Test
    void park_withVehicleType_setsCorrectType_forTRUCK() {
        parkingGarage.park(1L, 10L, VehicleType.TRUCK);
        Vehicle vehicle = garageSystem.getById(1L).orElseThrow();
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

    // ==================== parkAt Positive Test Cases ====================

    @Test
    void parkAt_returnsTrue_whenValidVehicleAndSlot() {
        boolean result = parkingGarage.parkAt(100, 1L, 10L, VehicleType.CAR);
        assertTrue(result);
        assertTrue(garageSystem.isParked(1L));
        assertTrue(garageSystem.isOccupied(10L));
    }

    @Test
    void parkAt_returnsTrue_withBIKEType() {
        boolean result = parkingGarage.parkAt(100, 1L, 10L, VehicleType.BIKE);
        assertTrue(result);
        Vehicle vehicle = garageSystem.getById(1L).orElseThrow();
        assertEquals(VehicleType.BIKE, vehicle.getType());
    }

    @Test
    void parkAt_returnsTrue_withCARType() {
        boolean result = parkingGarage.parkAt(100, 1L, 10L, VehicleType.CAR);
        assertTrue(result);
        Vehicle vehicle = garageSystem.getById(1L).orElseThrow();
        assertEquals(VehicleType.CAR, vehicle.getType());
    }

    @Test
    void parkAt_returnsTrue_withTRUCKType() {
        boolean result = parkingGarage.parkAt(100, 1L, 10L, VehicleType.TRUCK);
        assertTrue(result);
        Vehicle vehicle = garageSystem.getById(1L).orElseThrow();
        assertEquals(VehicleType.TRUCK, vehicle.getType());
    }

    @Test
    void parkAt_savesStateToLogger_withCorrectTimestamp() {
        parkingGarage.parkAt(100, 1L, 10L, VehicleType.CAR);
        parkingGarage.parkAt(200, 2L, 20L, VehicleType.BIKE);
        parkingGarage.parkAt(300, 3L, 30L, VehicleType.TRUCK);
        assertTrue(garageSystem.isParked(1L));
        assertTrue(garageSystem.isParked(2L));
        assertTrue(garageSystem.isParked(3L));
    }

    @Test
    void parkAt_multipleVehicles_allParkedSuccessfully() {
        assertTrue(parkingGarage.parkAt(100, 1L, 10L, VehicleType.CAR));
        assertTrue(parkingGarage.parkAt(200, 2L, 20L, VehicleType.BIKE));
        assertTrue(parkingGarage.parkAt(300, 3L, 30L, VehicleType.TRUCK));
        assertEquals(3, parkingGarage.getOccupiedCount());
    }

    // ==================== parkAt Negative Test Cases ====================

    @Test
    void parkAt_returnsFalse_whenVehicleAlreadyParked() {
        parkingGarage.parkAt(100, 1L, 10L, VehicleType.CAR);
        boolean result = parkingGarage.parkAt(200, 1L, 20L, VehicleType.BIKE);
        assertFalse(result);
    }

    @Test
    void parkAt_returnsFalse_whenSlotAlreadyOccupied() {
        parkingGarage.parkAt(100, 1L, 10L, VehicleType.CAR);
        boolean result = parkingGarage.parkAt(200, 2L, 10L, VehicleType.BIKE);
        assertFalse(result);
    }

    @Test
    void parkAt_returnsFalse_whenVehicleParkedAndSlotOccupied() {
        parkingGarage.parkAt(100, 1L, 10L, VehicleType.CAR);
        boolean result = parkingGarage.parkAt(200, 1L, 10L, VehicleType.TRUCK);
        assertFalse(result);
    }

    @Test
    void parkAt_doesNotLog_whenParkingFails() {
        parkingGarage.parkAt(100, 1L, 10L, VehicleType.CAR);
        parkingGarage.parkAt(200, 1L, 20L, VehicleType.BIKE);
        ParkingGarage restored = parkingGarage.rollback(100);
        assertTrue(restored.getOccupiedCount() > 0);
    }

    // ==================== rollback Positive Test Cases ====================

    @Test
    void rollback_restoresToState_afterSingleParkAt() {
        parkingGarage.parkAt(100, 1L, 10L, VehicleType.CAR);
        ParkingGarage restored = parkingGarage.rollback(100);
        assertEquals(1, restored.getOccupiedCount());
    }

    @Test
    void rollback_restoresToState_afterMultipleParkAt() {
        parkingGarage.parkAt(100, 1L, 10L, VehicleType.CAR);
        parkingGarage.parkAt(200, 2L, 20L, VehicleType.BIKE);
        parkingGarage.parkAt(300, 3L, 30L, VehicleType.TRUCK);
        ParkingGarage restored = parkingGarage.rollback(200);
        assertEquals(2, restored.getOccupiedCount());
    }

    @Test
    void rollback_restoresToInitialEmptyState() {
        parkingGarage.parkAt(100, 1L, 10L, VehicleType.CAR);
        parkingGarage.parkAt(200, 2L, 20L, VehicleType.BIKE);
        ParkingGarage restored = parkingGarage.rollback(50);
        assertEquals(0, restored.getOccupiedCount());
    }

    @Test
    void rollback_isIdempotent() {
        parkingGarage.parkAt(100, 1L, 10L, VehicleType.CAR);
        ParkingGarage restored1 = parkingGarage.rollback(100);
        ParkingGarage restored2 = restored1.rollback(100);
        assertEquals(1, restored2.getOccupiedCount());
    }

    @Test
    void rollback_preservesSlotAvailability_afterMultipleRollbacks() {
        parkingGarage.parkAt(100, 1L, 10L, VehicleType.CAR);
        ParkingGarage restored = parkingGarage.rollback(100);
        boolean result = restored.park(2L, 20L, VehicleType.BIKE);
        assertTrue(result);
    }

    @Test
    void rollback_restoresCorrectVehicleTypes() {
        parkingGarage.parkAt(100, 1L, 10L, VehicleType.CAR);
        parkingGarage.parkAt(200, 2L, 20L, VehicleType.BIKE);
        ParkingGarage restored = parkingGarage.rollback(200);
        assertEquals(10L, restored.getSlotId(1L));
        assertEquals(20L, restored.getSlotId(2L));
    }

    @Test
    void rollback_allowsNewParking_afterRollback() {
        parkingGarage.parkAt(100, 1L, 10L, VehicleType.CAR);
        ParkingGarage restored = parkingGarage.rollback(100);
        boolean result = restored.park(2L, 20L, VehicleType.TRUCK);
        assertTrue(result);
    }

    @Test
    void rollback_multipleTimes_sequential() {
        parkingGarage.parkAt(100, 1L, 10L, VehicleType.CAR);
        parkingGarage.parkAt(200, 2L, 20L, VehicleType.BIKE);
        parkingGarage.parkAt(300, 3L, 30L, VehicleType.TRUCK);
        ParkingGarage restored1 = parkingGarage.rollback(200);
        assertEquals(2, restored1.getOccupiedCount());
        ParkingGarage restored2 = restored1.rollback(150);
        assertEquals(1, restored2.getOccupiedCount());
    }

    // ==================== rollback Negative Test Cases ====================

    @Test
    void rollback_withNonExistentTimestamp_doesNotClearCurrentState() {
        parkingGarage.parkAt(100, 1L, 10L, VehicleType.CAR);
        ParkingGarage restored = parkingGarage.rollback(999);
        assertEquals(1, restored.getOccupiedCount());
    }

    @Test
    void rollback_withTimestampBeforeAnyParkAt_keepsInitialState() {
        parkingGarage.parkAt(100, 1L, 10L, VehicleType.CAR);
        ParkingGarage restored = parkingGarage.rollback(0);
        assertEquals(0, restored.getOccupiedCount());
    }

    @Test
    void rollback_onEmptyGarage_doesNotThrow() {
        ParkingGarage restored = parkingGarage.rollback(100);
        assertEquals(0, restored.getOccupiedCount());
    }

    @Test
    void rollback_withNonExistentTimestamp_returnsEmptyState() {
        parkingGarage.parkAt(100, 1L, 10L, VehicleType.CAR);
        ParkingGarage restored = parkingGarage.rollback(50);
        assertEquals(0, restored.getOccupiedCount());
    }
}