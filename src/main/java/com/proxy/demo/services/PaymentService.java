package com.proxy.demo.services;

import com.proxy.demo.interfaces.MicroserviceProxy;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class PaymentService implements MicroserviceProxy<Object> {

    private static final String SERVICE_ID = "payments";
    private final List<Map<String, Object>> payments = new ArrayList<>();
    private final Random random = new Random();

    @Override
    public Object execute(String operation, Object... params) {
        if (random.nextDouble() < 0.10) {
            throw new RuntimeException("PaymentService: fallo aleatorio simulado");
        }
        return switch (operation) {
            case "processPayment" -> processPayment((String) params[0], (double) params[1]);
            case "refundPayment" -> refundPayment((String) params[0]);
            case "listPayments" -> listPayments();
            case "getPayment" -> getPayment((String) params[0]);
            default -> throw new IllegalArgumentException("Operación no válida: " + operation);
        };
    }

    private Map<String, Object> processPayment(String orderId, double amount) {
        Map<String, Object> payment = new HashMap<>();
        payment.put("paymentId", UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        payment.put("orderId", orderId);
        payment.put("amount", amount);
        payment.put("status", "PAID");
        payments.add(payment);
        return payment;
    }

    private String refundPayment(String paymentId) {
        payments.stream()
                .filter(p -> paymentId.equals(p.get("paymentId")))
                .findFirst()
                .ifPresent(p -> p.put("status", "REFUNDED"));
        return "Pago " + paymentId + " reembolsado";
    }

    private List<Map<String, Object>> listPayments() { return new ArrayList<>(payments); }

    private Map<String, Object> getPayment(String paymentId) {
        return payments.stream()
                .filter(p -> paymentId.equals(p.get("paymentId")))
                .findFirst()
                .orElse(Map.of("error", "Pago no encontrado"));
    }

    public String getServiceId() { return SERVICE_ID; }
}