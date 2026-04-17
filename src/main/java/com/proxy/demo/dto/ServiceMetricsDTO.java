package com.proxy.demo.dto;

public class ServiceMetricsDTO {

    private String serviceId;
    private long totalCalls;
    private long successCalls;
    private long errorCalls;
    private double errorRate;
    private double avgResponseTime;

    public ServiceMetricsDTO(String serviceId, long totalCalls, long successCalls,
                              long errorCalls, double errorRate, double avgResponseTime) {
        this.serviceId = serviceId;
        this.totalCalls = totalCalls;
        this.successCalls = successCalls;
        this.errorCalls = errorCalls;
        this.errorRate = errorRate;
        this.avgResponseTime = avgResponseTime;
    }

    public String getServiceId() { return serviceId; }
    public long getTotalCalls() { return totalCalls; }
    public long getSuccessCalls() { return successCalls; }
    public long getErrorCalls() { return errorCalls; }
    public double getErrorRate() { return errorRate; }
    public double getAvgResponseTime() { return avgResponseTime; }
}