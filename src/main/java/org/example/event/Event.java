package org.example.event;

public interface Event<T> {
    int getTimestamp();
    void apply(T entity);
}
