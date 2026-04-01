package org.example.service;

import java.util.HashMap;
import java.util.Map;

public class LoggerImpl<T> implements Logger<T> {
    private final Map<Integer, T> timestamps;

    public LoggerImpl(Map<Integer, T> timestamps) {
        this.timestamps = timestamps;
    }

    public LoggerImpl() {
        this.timestamps = new HashMap<>();
    }

    @Override
    public void save(int timestamp, T snapshot) {
        timestamps.put(timestamp, snapshot);
    }

    @Override
    public T restore(int timestamp) {
        return timestamps.get(timestamp);
    }
}
