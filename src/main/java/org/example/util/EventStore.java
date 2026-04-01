package org.example.util;

import org.example.event.Event;

import java.util.function.Supplier;

public interface EventStore<T> {
    boolean addEvent(Event<T> event);
    T getStateAt(int timestamp, Supplier<T> factory);
    T getStateAt(int timestamp, T existingEntity);
}
