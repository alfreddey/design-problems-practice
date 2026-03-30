package org.example;

import org.example.enums.HourlyRate;

public class TruckHourlyRateCalculator implements HourlyRateCalculator {
    @Override
    public Long calculateHourlyRate(int hour) {
        return HourlyRate.TRUCK.getCost() * hour;
    }
}
