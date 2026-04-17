package com.proxy.demo.dto;

import java.util.List;

public class MetricsSummaryDTO {

    private long totalCalls;
    private double globalErrorRate;
    private double globalAvgResponseTime;
    private List<ServiceMetricsDTO> services;

    public MetricsSummaryDTO(long totalCalls, double globalErrorRate,
                              double globalAvgResponseTime, List<ServiceMetricsDTO> services) {
        this.totalCalls = totalCalls;
        this.globalErrorRate = globalErrorRate;
        this.globalAvgResponseTime = globalAvgResponseTime;
        this.services = services;
    }

    public long getTotalCalls() { return totalCalls; }
    public double getGlobalErrorRate() { return globalErrorRate; }
    public double getGlobalAvgResponseTime() { return globalAvgResponseTime; }
    public List<ServiceMetricsDTO> getServices() { return services; }
}