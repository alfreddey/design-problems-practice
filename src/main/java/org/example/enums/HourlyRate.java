package org.example.enums;

public enum HourlyRate {
    BIKE(1L),
    CAR(2L),
    TRUCK(5L);

    private final Long cost;

    HourlyRate(Long cost) {
        this.cost = cost;
    }

    public Long getCost() {
        return this.cost;
    }
}
