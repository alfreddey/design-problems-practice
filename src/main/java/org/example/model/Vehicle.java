package org.example.model;

import org.example.enums.VehicleType;

public class Vehicle {
    private final Long id;
    private final Long slotId;
    private VehicleType type;

    public Vehicle(Long id, Long slotId, VehicleType vehicleType) {
        this.id = id;
        this.slotId = slotId;
        this.type = vehicleType;
    }

    public Vehicle (Long id, Long slotId) {
        this.id = id;
        this.slotId = slotId;
    }

    public Vehicle(Builder builder) {
        this.id = builder.id;
        this.slotId = builder.slotId;
        this.type = builder.type;
    }

    public Long getId() {
        return id;
    }

    public Long getSlotId() {
        return slotId;
    }

    public VehicleType getType() {
        return type;
    }

    public static Builder toBuilder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private Long slotId;
        private VehicleType type;

        public Builder() {}

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder slotId(Long slotId) {
            this.slotId = slotId;
            return this;
        }

        public Builder type(VehicleType vehicleType) {
            this.type = vehicleType;
            return this;
        }

        public Vehicle build() {
            return new Vehicle(this);
        }
    }
}
