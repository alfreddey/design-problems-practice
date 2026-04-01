# Parking Lot Management System

A Java-based parking garage system with event-sourcing capabilities, built to demonstrate SOLID principles and OOP design patterns.

## Features

- **Vehicle Management**: Park and unpark vehicles (BIKE, CAR, TRUCK)
- **Slot Management**: Check slot occupancy, query vehicles by slot range
- **Fee Calculation**: Calculate parking fees based on vehicle type and duration
- **Event Sourcing**: Time-travel capability via `parkAt()` and `rollback()`
- **Console Interface**: Interactive menu-driven CLI application

## Design Decisions

This project follows **SOLID principles** and applies various **OOP design patterns**. While it may be considered over-engineered for a simple parking system, the purpose is to better understand when and how to apply these concepts in real-world scenarios.

## Design Patterns Used

### Strategy Pattern
Pricing strategy based on vehicle type:

```java
// Interface
public interface HourlyRateCalculator {
    Long calculateHourlyRate(int hour);
}

// Implementations
public class CarHourlyRateCalculator implements HourlyRateCalculator { ... }
public class BikeHourlyRateCalculator implements HourlyRateCalculator { ... }
public class TruckHourlyRateCalculator implements HourlyRateCalculator { ... }
```

### Repository Pattern
Data access abstraction:

```java
// Interface
public interface GarageRepository {
    void save(Vehicle vehicle);
    boolean exists(Long vehicleId);
    Collection<Vehicle> findAll();
    Optional<Vehicle> findById(Long vehicleId);
    Optional<Vehicle> findBySlotId(Long slotId);
    boolean deleteById(Long vehicleId);
}

// Implementation
public class GarageRepositoryImpl implements GarageRepository { ... }
```

### Builder Pattern
Fluent object construction:

```java
Vehicle vehicle = Vehicle.toBuilder()
    .id(1L)
    .slotId(5L)
    .type(VehicleType.CAR)
    .build();
```

### Facade Pattern
Unified interface for complex subsystems:

```java
// ParkingGarage wraps GarageSystem, ParkingFeeCalculator, and EventStore
ParkingGarage garage = new ParkingGarage();
garage.park(1L, 5L, VehicleType.CAR);
```

### Event Sourcing
State stored as a sequence of events for time-travel:

```java
// Park at a specific timestamp
garage.parkAt(10, 1L, 5L, VehicleType.CAR);

// Rollback to a previous state
ParkingGarage restored = garage.rollback(5);
```

## Project Structure

```
org.example
├── Main.java                           # Console application entry point
├── ParkingGarage.java                  # Facade class
├── model/
│   └── Vehicle.java                    # Vehicle entity with Builder
├── service/
│   ├── GarageSystem.java              # Interface for garage operations
│   ├── InMemoryGarageSystemImpl.java   # Default implementation
│   ├── ParkingFeeCalculator.java      # Fee calculation interface
│   └── ParkingFeeCalculatorImpl.java  # Implementation
├── repository/
│   ├── GarageRepository.java          # Data access interface
│   └── GarageRepositoryImpl.java      # In-memory implementation
├── event/
│   ├── Event.java                     # Event sourcing interface
│   ├── ParkEvent.java                 # Park event implementation
│   └── UnparkEvent.java                # Unpark event implementation
├── util/
│   ├── EventStore.java                # Event store interface
│   ├── EventStoreImpl.java             # Event store implementation
│   └── HourlyRateCalculator.java      # Strategy interface
└── enums/
    ├── VehicleType.java                # BIKE, CAR, TRUCK
    └── HourlyRate.java                 # Pricing constants
```

## Setup Instructions

### Prerequisites
- Java 25+
- Maven 3.9+

### Build

```bash
mvn compile
```

### Run

From IDE:
1. Open `Main.java` in IntelliJ IDEA
2. Right-click and select **Run 'Main.main()'**

From terminal:
```bash
mvn exec:java -Dexec.mainClass="org.example.Main"
```

## Console Menu

```
=== Parking Garage Console ===
1. Park a vehicle
2. Unpark a vehicle
3. Check slot occupancy
4. View vehicles by slot range
5. Calculate parking fee
6. Show status
7. Park at timestamp
8. Rollback to timestamp
9. Exit
```

### Usage Examples

**Park a vehicle:**
```
Enter choice: 1
Enter vehicle ID: 1
Enter slot ID: 5
Enter vehicle type (BIKE/CAR/TRUCK): CAR
Vehicle 1 parked at slot 5
```

**Calculate fee:**
```
Enter choice: 5
Enter vehicle ID: 1
Enter hours parked: 3
Parking fee for 3 hours: $15
```

**Event-sourcing (time-travel):**
```
Enter choice: 7
Enter timestamp: 10
Enter vehicle ID: 2
Enter slot ID: 3
Enter vehicle type (BIKE/CAR/TRUCK): TRUCK
Vehicle 2 parked at slot 3 (timestamp: 10)

Enter choice: 8
Enter timestamp to rollback to: 5
Rolled back to timestamp 5
Occupied slots after rollback: 0
```

## Testing

```bash
mvn test
```

## License

MIT License