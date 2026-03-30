# Parking Lot Management System (PLMS)

**Description**  
Backend for a smart parking garage. Manages fixed slots, vehicle categories, dynamic fees, and historical rollback for auditing past states.

## Levels

### Level 1: Core Parking Operations
- **PARK(vehicleId, slotId)**: Assign vehicle to slot. Return `"true"` if successful, `"false"` if slot occupied or vehicle already parked.
- **UNPARK(vehicleId)**: Remove vehicle. Return `"true"` if removed, `"false"` otherwise.
- **GET_SLOT(vehicleId)**: Return slotId or `"-1"` if not parked.

### Level 2: Range Queries and Statistics
- **GET_VEHICLES_BY_SLOT_RANGE(start, end)**: Comma-separated vehicleIds in [start, end], ordered by slotId (skip empty slots).
- **GET_OCCUPIED_COUNT()**: Total vehicles currently parked.

### Level 3: Vehicle Types and Fee Calculation
- **PARK_TYPE(vehicleId, slotId, type)**: PARK with type (`BIKE`, `CAR`, `TRUCK`).
- **CALCULATE_FEE(vehicleId, hours)**: Fee based on type and hours (ceil).  
  Rates: `BIKE`: $1/hr, `CAR`: $2/hr, `TRUCK`: $5/hr.  
  Return `"0"` if not parked.  
  Example: TRUCK for 3 hours → `"15"`.

### Level 4: Temporal Audit & Rollback
- **PARK_AT(timestamp, vehicleId, slotId, type)**: Park at specific time.
- **UNPARK_AT(timestamp, vehicleId)**: Unpark at time (records fee using Level 3 rates).
- **ROLLBACK(timestamp)**: Revert to state at given timestamp. Invalidates later actions.

## Constraints
- Calls: ≤ 5×10⁴
- slotId: 1 ≤ slotId ≤ 10⁶
- vehicleId: string ≤ 10 chars
- Timestamps: non-negative, strictly increasing

## Example
**Input:**
- PARK_AT(10, "V1", 5, "CAR")
- PARK_AT(20, "V2", 10, "BIKE")
- UNPARK_AT(50, "V1")
- GET_OCCUPIED_COUNT()
- ROLLBACK(30)
- GET_OCCUPIED_COUNT()

**Output:**
- "true"
- "true"
- "true"
- "1"
- "true"
- "2"