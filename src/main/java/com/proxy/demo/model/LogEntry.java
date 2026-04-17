package com.proxy.demo.model;

import java.time.LocalDateTime;

public class LogEntry {

    private String requestId;
    private String serviceId;
    private String operation;
    private long durationMs;
    private String status;
    private String errorMessage;
    private LocalDateTime timestamp;
    private Object response;

    public LogEntry(String requestId, String serviceId, String operation,
                    long durationMs, String status, String errorMessage,
                    LocalDateTime timestamp, Object response) {
        this.requestId = requestId;
        this.serviceId = serviceId;
        this.operation = operation;
        this.durationMs = durationMs;
        this.status = status;
        this.errorMessage = errorMessage;
        this.timestamp = timestamp;
        this.response = response;
    }

    public String getRequestId() { return requestId; }
    public String getServiceId() { return serviceId; }
    public String getOperation() { return operation; }
    public long getDurationMs() { return durationMs; }
    public String getStatus() { return status; }
    public String getErrorMessage() { return errorMessage; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public Object getResponse() { return response; }
}