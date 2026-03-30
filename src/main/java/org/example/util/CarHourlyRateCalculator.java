package org.example.util;

import org.example.enums.HourlyRate;

public class CarHourlyRateCalculator implements HourlyRateCalculator {
    @Override
    public Long calculateHourlyRate(int hour) {
        return HourlyRate.CAR.getCost() * hour;
    }
}
