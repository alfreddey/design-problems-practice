package org.example.service;

import org.example.enums.VehicleType;

public interface ParkingFeeCalculator {
    Long calculateFee(VehicleType vehicleType, int hour);
}
