package org.example;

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
