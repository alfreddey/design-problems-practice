package org.example.util;

import org.example.ParkingGarage;
import org.example.event.Event;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

public class EventStoreImpl<T extends ParkingGarage> implements EventStore<T> {
    private final List<Event<T>> events;

    public EventStoreImpl(List<Event<T>> events) {
        this.events = events;
    }

    public EventStoreImpl() {
        this(new ArrayList<>());
    }

    @Override
    public boolean addEvent(Event<T> event) {
        return events.add(event);
    }

    @Override
    public T getStateAt(int timestamp, Supplier<T> factory) {
        return getStateAt(timestamp, factory.get());
    }

    public T getStateAt(int timestamp, T existingEntity) {
        events.stream()
                .sorted(Comparator.comparingLong(Event::getTimestamp))
                .filter(event -> event.getTimestamp() <= timestamp)
                .forEach(event -> event.apply(existingEntity));

        return existingEntity;
    }
}
