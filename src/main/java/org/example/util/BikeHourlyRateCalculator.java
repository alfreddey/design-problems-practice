package org.example.util;

import org.example.enums.HourlyRate;

public class BikeHourlyRateCalculator implements HourlyRateCalculator {
    @Override
    public Long calculateHourlyRate(int hour) {
        return HourlyRate.BIKE.getCost() * hour;
    }
}
