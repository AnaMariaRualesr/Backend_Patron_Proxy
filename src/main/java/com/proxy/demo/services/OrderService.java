package com.proxy.demo.services;

import com.proxy.demo.interfaces.MicroserviceProxy;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class OrderService implements MicroserviceProxy<Object> {

    private static final String SERVICE_ID = "orders";
    private final List<Map<String, Object>> orders = new ArrayList<>();

    @Override
    public Object execute(String operation, Object... params) {
        return switch (operation) {
            case "createOrder" -> createOrder((String) params[0], (int) params[1]);
            case "listOrders" -> listOrders();
            case "getOrder" -> getOrder((String) params[0]);
            case "cancelOrder" -> cancelOrder((String) params[0]);
            default -> throw new IllegalArgumentException("Operación no válida: " + operation);
        };
    }

    private Map<String, Object> createOrder(String product, int quantity) {
        Map<String, Object> order = new HashMap<>();
        order.put("orderId", UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.put("product", product);
        order.put("quantity", quantity);
        order.put("status", "CREATED");
        orders.add(order);
        return order;
    }

    private List<Map<String, Object>> listOrders() { return new ArrayList<>(orders); }

    private Map<String, Object> getOrder(String orderId) {
        return orders.stream()
                .filter(o -> orderId.equals(o.get("orderId")))
                .findFirst()
                .orElse(Map.of("error", "Orden no encontrada"));
    }

    private String cancelOrder(String orderId) {
        orders.stream()
                .filter(o -> orderId.equals(o.get("orderId")))
                .findFirst()
                .ifPresent(o -> o.put("status", "CANCELLED"));
        return "Orden " + orderId + " cancelada";
    }

    public String getServiceId() { return SERVICE_ID; }
}
