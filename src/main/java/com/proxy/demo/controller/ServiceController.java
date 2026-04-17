package com.proxy.demo.controller;

import com.proxy.demo.proxy.LoggingProxy;
import com.proxy.demo.services.InventoryService;
import com.proxy.demo.services.OrderService;
import com.proxy.demo.services.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/services")
public class ServiceController {

    private final LoggingProxy<Object> inventoryProxy;
    private final LoggingProxy<Object> ordersProxy;
    private final LoggingProxy<Object> paymentsProxy;

    public ServiceController(InventoryService inventoryService,
                             OrderService orderService,
                             PaymentService paymentService) {
        this.inventoryProxy = new LoggingProxy<>(inventoryService, "inventory");
        this.ordersProxy = new LoggingProxy<>(orderService, "orders");
        this.paymentsProxy = new LoggingProxy<>(paymentService, "payments");
    }

    @PostMapping("/inventory/{operation}")
    public ResponseEntity<Object> inventory(@PathVariable String operation,
                                            @RequestBody(required = false) Map<String, Object> body) {
        try {
            Object[] params = extractParams(body);
            return ResponseEntity.ok(inventoryProxy.execute(operation, params));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/orders/{operation}")
    public ResponseEntity<Object> orders(@PathVariable String operation,
                                         @RequestBody(required = false) Map<String, Object> body) {
        try {
            Object[] params = extractParams(body);
            return ResponseEntity.ok(ordersProxy.execute(operation, params));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/payments/{operation}")
    public ResponseEntity<Object> payments(@PathVariable String operation,
                                           @RequestBody(required = false) Map<String, Object> body) {
        try {
            Object[] params = extractParams(body);
            return ResponseEntity.ok(paymentsProxy.execute(operation, params));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    private Object[] extractParams(Map<String, Object> body) {
        if (body == null || body.isEmpty()) return new Object[]{};
        return body.values().toArray();
    }
}