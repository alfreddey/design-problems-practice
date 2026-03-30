package org.example.service;

import org.example.util.BikeHourlyRateCalculator;
import org.example.util.CarHourlyRateCalculator;
import org.example.util.HourlyRateCalculator;
import org.example.util.TruckHourlyRateCalculator;
import org.example.enums.VehicleType;

import java.util.HashMap;
import java.util.Map;

public class ParkingFeeCalculatorImpl implements ParkingFeeCalculator {
    private final Map<VehicleType, HourlyRateCalculator> hourlyRateCalculatorMap;

    public ParkingFeeCalculatorImpl() {
        this.hourlyRateCalculatorMap = new HashMap<>();
        hourlyRateCalculatorMap.put(VehicleType.BIKE, new BikeHourlyRateCalculator());
        hourlyRateCalculatorMap.put(VehicleType.TRUCK, new TruckHourlyRateCalculator());
        hourlyRateCalculatorMap.put(VehicleType.CAR, new CarHourlyRateCalculator());
    }

    public ParkingFeeCalculatorImpl(Map<VehicleType, HourlyRateCalculator> hourlyRateCalculator) {
        this.hourlyRateCalculatorMap = hourlyRateCalculator;
    }

    @Override
    public Long calculateFee(VehicleType vehicleType, int hour) {
        return hourlyRateCalculatorMap.get(vehicleType).calculateHourlyRate(hour);
    }
}
