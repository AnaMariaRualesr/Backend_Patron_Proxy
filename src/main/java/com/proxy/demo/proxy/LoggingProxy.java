package com.proxy.demo.proxy;

import com.proxy.demo.interfaces.MicroserviceProxy;
import com.proxy.demo.model.LogEntry;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LoggingProxy<T> implements MicroserviceProxy<T> {

    private final MicroserviceProxy<T> realService;
    private final String serviceId;
    private static final List<LogEntry> logs = new ArrayList<>();

    public LoggingProxy(MicroserviceProxy<T> realService, String serviceId) {
        this.realService = realService;
        this.serviceId = serviceId;
    }

    @Override
    public T execute(String operation, Object... params) {
        String requestId = UUID.randomUUID().toString();
        long start = System.currentTimeMillis();
        try {
            T result = realService.execute(operation, params);
            long duration = System.currentTimeMillis() - start;
            logs.add(new LogEntry(requestId, serviceId, operation, duration, "SUCCESS", null, LocalDateTime.now(), result));
            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - start;
            logs.add(new LogEntry(requestId, serviceId, operation, duration, "ERROR", e.getMessage(), LocalDateTime.now(), null));
            throw e;
        }
    }

    public static List<LogEntry> getLogs() { return logs; }
}