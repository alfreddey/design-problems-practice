package org.example;

import org.example.enums.VehicleType;
import org.example.model.Vehicle;

import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final ParkingGarage parkingGarage = new ParkingGarage();
    private static int currentTimestamp = 0;

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            showMenu();
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> parkVehicle();
                case 2 -> unparkVehicle();
                case 3 -> checkSlot();
                case 4 -> viewVehiclesByRange();
                case 5 -> calculateFee();
                case 6 -> showStatus();
                case 7 -> parkAtTimestamp();
                case 8 -> rollback();
                case 9 -> {
                    running = false;
                    System.out.println("Goodbye!");
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
            System.out.println();
        }
    }

    private static void showMenu() {
        System.out.println("=== Parking Garage Console ===");
        System.out.println("1. Park a vehicle");
        System.out.println("2. Unpark a vehicle");
        System.out.println("3. Check slot occupancy");
        System.out.println("4. View vehicles by slot range");
        System.out.println("5. Calculate parking fee");
        System.out.println("6. Show status");
        System.out.println("7. Park at timestamp");
        System.out.println("8. Rollback to timestamp");
        System.out.println("9. Exit");
    }

    private static void parkVehicle() {
        Long vehicleId = readLong("Enter vehicle ID: ");
        Long slotId = readLong("Enter slot ID: ");
        VehicleType type = readVehicleType("Enter vehicle type (BIKE/CAR/TRUCK): ");

        boolean success = parkingGarage.park(vehicleId, slotId, type);
        if (success) {
            System.out.println("Vehicle " + vehicleId + " parked at slot " + slotId);
            currentTimestamp++;
        } else {
            System.out.println("Failed to park: vehicle or slot already in use");
        }
    }

    private static void unparkVehicle() {
        Long vehicleId = readLong("Enter vehicle ID to unpark: ");

        boolean success = parkingGarage.unpark(vehicleId);
        if (success) {
            System.out.println("Vehicle " + vehicleId + " unparked successfully");
            currentTimestamp++;
        } else {
            System.out.println("Failed to unpark: vehicle not found");
        }
    }

    private static void checkSlot() {
        Long slotId = readLong("Enter slot ID to check: ");

        boolean occupied = parkingGarage.isOccupied(slotId);
        System.out.println("Slot " + slotId + " is " + (occupied ? "OCCUPIED" : "FREE"));
    }

    private static void viewVehiclesByRange() {
        Long start = readLong("Enter start slot: ");
        Long end = readLong("Enter end slot: ");

        String vehicles = parkingGarage.getVehiclesBySlotRange(start, end);
        System.out.println("Vehicles in slots " + start + " to " + end + ": " + vehicles);
    }

    private static void calculateFee() {
        Long vehicleId = readLong("Enter vehicle ID: ");
        int hours = readInt("Enter hours parked: ");

        Long fee = parkingGarage.calculateFee(vehicleId, hours);
        if (fee > 0) {
            System.out.println("Parking fee for " + hours + " hours: $" + fee);
        } else {
            System.out.println("Vehicle not found");
        }
    }

    private static void showStatus() {
        int count = parkingGarage.getOccupiedCount();
        System.out.println("Occupied slots: " + count);

        var vehicles = parkingGarage.getAll();
        if (vehicles.isEmpty()) {
            System.out.println("No vehicles parked");
        } else {
            System.out.println("Parked vehicles:");
            for (Vehicle v : vehicles) {
                System.out.println("  - Vehicle ID: " + v.getId() + ", Slot: " + v.getSlotId() + ", Type: " + v.getType());
            }
        }
    }

    private static void parkAtTimestamp() {
        int timestamp = readInt("Enter timestamp: ");
        Long vehicleId = readLong("Enter vehicle ID: ");
        Long slotId = readLong("Enter slot ID: ");
        VehicleType type = readVehicleType("Enter vehicle type (BIKE/CAR/TRUCK): ");

        boolean success = parkingGarage.parkAt(timestamp, vehicleId, slotId, type);
        if (success) {
            System.out.println("Vehicle " + vehicleId + " parked at slot " + slotId + " (timestamp: " + timestamp + ")");
        } else {
            System.out.println("Failed to park: vehicle or slot already in use at that timestamp");
        }
    }

    private static void rollback() {
        int timestamp = readInt("Enter timestamp to rollback to: ");

        ParkingGarage restored = parkingGarage.rollback(timestamp);
        System.out.println("Rolled back to timestamp " + timestamp);

        int count = restored.getOccupiedCount();
        System.out.println("Occupied slots after rollback: " + count);

        var vehicles = restored.getAll();
        if (vehicles.isEmpty()) {
            System.out.println("No vehicles parked");
        } else {
            System.out.println("Parked vehicles after rollback:");
            for (Vehicle v : vehicles) {
                System.out.println("  - Vehicle ID: " + v.getId() + ", Slot: " + v.getSlotId() + ", Type: " + v.getType());
            }
        }
    }

    private static VehicleType readVehicleType(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toUpperCase();
            try {
                return VehicleType.valueOf(input);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid type. Use BIKE, CAR, or TRUCK");
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }

    private static Long readLong(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Long.parseLong(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }
}