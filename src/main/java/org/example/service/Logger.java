package org.example.service;

public interface Logger<T> {
    void save(int timestamp, T snapshot);
    T restore(int timestamp);
}
