package com.proxy.demo.services;

import com.proxy.demo.interfaces.MicroserviceProxy;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class InventoryService implements MicroserviceProxy<Object> {

    private static final String SERVICE_ID = "inventory";
    private final Map<String, Integer> stock = new HashMap<>();

    public InventoryService() {
        stock.put("laptop", 50);
        stock.put("phone", 120);
        stock.put("tablet", 30);
        stock.put("monitor", 15);
        stock.put("keyboard", 200);
    }

    @Override
    public Object execute(String operation, Object... params) {
        return switch (operation) {
            case "checkStock" -> checkStock();
            case "updateStock" -> updateStock((String) params[0], (int) params[1]);
            case "getProduct" -> getProduct((String) params[0]);
            case "listProducts" -> stock.keySet();
            default -> throw new IllegalArgumentException("Operación no válida: " + operation);
        };
    }

    private Map<String, Integer> checkStock() { return new HashMap<>(stock); }

    private String updateStock(String product, int quantity) {
        stock.put(product, quantity);
        return "Stock actualizado: " + product + " = " + quantity;
    }

    private Map<String, Object> getProduct(String product) {
        Map<String, Object> result = new HashMap<>();
        result.put("product", product);
        result.put("stock", stock.getOrDefault(product, 0));
        return result;
    }

    public String getServiceId() { return SERVICE_ID; }
}