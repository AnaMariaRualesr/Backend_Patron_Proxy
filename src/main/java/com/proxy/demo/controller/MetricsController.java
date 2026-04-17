package com.proxy.demo.controller;

import com.proxy.demo.dto.MetricsSummaryDTO;
import com.proxy.demo.dto.ServiceMetricsDTO;
import com.proxy.demo.model.LogEntry;
import com.proxy.demo.proxy.LoggingProxy;
import com.proxy.demo.services.InventoryService;
import com.proxy.demo.services.OrderService;
import com.proxy.demo.services.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/metrics")
public class MetricsController {

    private final LoggingProxy<Object> inventoryProxy;
    private final LoggingProxy<Object> ordersProxy;
    private final LoggingProxy<Object> paymentsProxy;

    private static final List<String> INVENTORY_OPS = List.of("checkStock", "listProducts");
    private static final List<String> ORDER_OPS = List.of("listOrders", "createOrder");
    private static final List<String> PAYMENT_OPS = List.of("listPayments", "processPayment");
    private static final Random random = new Random();

    public MetricsController(InventoryService inventoryService,
                             OrderService orderService,
                             PaymentService paymentService) {
        this.inventoryProxy = new LoggingProxy<>(inventoryService, "inventory");
        this.ordersProxy = new LoggingProxy<>(orderService, "orders");
        this.paymentsProxy = new LoggingProxy<>(paymentService, "payments");
    }

    @GetMapping("/summary")
    public ResponseEntity<MetricsSummaryDTO> getSummary() {
        List<LogEntry> logs = LoggingProxy.getLogs();
        List<String> serviceIds = List.of("inventory", "orders", "payments");

        List<ServiceMetricsDTO> services = serviceIds.stream().map(id -> {
            List<LogEntry> serviceLogs = logs.stream()
                    .filter(l -> l.getServiceId().equals(id))
                    .collect(Collectors.toList());
            long total = serviceLogs.size();
            long success = serviceLogs.stream().filter(l -> "SUCCESS".equals(l.getStatus())).count();
            long errors = total - success;
            double errorRate = total > 0 ? (double) errors / total * 100 : 0;
            double avgTime = serviceLogs.stream().mapToLong(LogEntry::getDurationMs).average().orElse(0);
            return new ServiceMetricsDTO(id, total, success, errors, errorRate, avgTime);
        }).collect(Collectors.toList());

        long totalCalls = logs.size();
        double globalErrorRate = totalCalls > 0
                ? (double) logs.stream().filter(l -> "ERROR".equals(l.getStatus())).count() / totalCalls * 100 : 0;
        double globalAvg = logs.stream().mapToLong(LogEntry::getDurationMs).average().orElse(0);

        return ResponseEntity.ok(new MetricsSummaryDTO(totalCalls, globalErrorRate, globalAvg, services));
    }

    @GetMapping("/logs")
    public ResponseEntity<List<LogEntry>> getLogs(
            @RequestParam(required = false) String service,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {

        List<LogEntry> logs = LoggingProxy.getLogs().stream()
                .filter(l -> service == null || l.getServiceId().equals(service))
                .filter(l -> status == null || l.getStatus().equals(status))
                .filter(l -> from == null || !l.getTimestamp().isBefore(LocalDateTime.parse(from)))
                .filter(l -> to == null || !l.getTimestamp().isAfter(LocalDateTime.parse(to)))
                .sorted(Comparator.comparing(LogEntry::getTimestamp).reversed())
                .collect(Collectors.toList());

        return ResponseEntity.ok(logs);
    }

    @PostMapping("/simulate-load")
    public ResponseEntity<Map<String, Object>> simulateLoad() {
        int total = 50;
        for (int i = 0; i < total; i++) {
            int service = random.nextInt(3);
            try {
                if (service == 0) {
                    inventoryProxy.execute(INVENTORY_OPS.get(random.nextInt(INVENTORY_OPS.size())));
                } else if (service == 1) {
                    ordersProxy.execute(ORDER_OPS.get(random.nextInt(ORDER_OPS.size())));
                } else {
                    paymentsProxy.execute(PAYMENT_OPS.get(random.nextInt(PAYMENT_OPS.size())));
                }
            } catch (Exception ignored) {}
        }
        return ResponseEntity.ok(Map.of("message", "Simulación completada", "calls", total));
    }
}