package com.foodcourt.controller;

import com.foodcourt.entity.Order;
import com.foodcourt.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * OrderController - Handles placing orders and retrieving orders.
 */
@RestController
@RequestMapping("/api/orders")
@CrossOrigin("*")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Place an order for a user.
     */
    @PostMapping("/place/{userId}")
    public ResponseEntity<?> placeOrder(@PathVariable Long userId,
                                        @RequestBody Map<String, Object> requestBody) {
        try {
            // Convert requestBody to Map<Long, Integer>
            Map<Long, Integer> itemsMap = new HashMap<>();

            if (requestBody.containsKey("items")) {
                Object itemsObj = requestBody.get("items");
                if (itemsObj instanceof Map<?, ?>) {
                    Map<?, ?> innerMap = (Map<?, ?>) itemsObj;
                    for (Map.Entry<?, ?> entry : innerMap.entrySet()) {
                        Long key = Long.parseLong(entry.getKey().toString());
                        Integer value = toInteger(entry.getValue());
                        itemsMap.put(key, value);
                    }
                } else {
                    return ResponseEntity.badRequest().body("Invalid 'items' format");
                }
            } else {
                for (Map.Entry<String, Object> entry : requestBody.entrySet()) {
                    Long key = Long.parseLong(entry.getKey());
                    Integer value = toInteger(entry.getValue());
                    itemsMap.put(key, value);
                }
            }

            // Place order
            Order order = orderService.placeOrder(userId, itemsMap);

            // Build response
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Order placed successfully!");
            response.put("orderId", order.getId());
            response.put("totalAmount", order.getTotalAmount());
            response.put("orderDate", order.getOrderDate());
            response.put("itemsCount", itemsMap.size());
            response.put("order", order);

            return ResponseEntity.ok(response);

        } catch (NumberFormatException nfe) {
            return ResponseEntity.badRequest().body("Invalid item id format.");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Failed to place order: " + e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserOrders(@PathVariable Long userId) {
        try {
            return ResponseEntity.ok(orderService.getOrdersByUser(userId));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Failed to fetch orders: " + e.getMessage());
        }
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllOrders() {
        try {
            return ResponseEntity.ok(orderService.getAllOrders());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Failed to fetch all orders: " + e.getMessage());
        }
    }

    // Helper: convert object to Integer
    private static Integer toInteger(Object o) {
        if (o == null) return 0;
        if (o instanceof Integer) return (Integer) o;
        if (o instanceof Number) return ((Number) o).intValue();
        if (o instanceof String) {
            try { return Integer.parseInt((String) o); } 
            catch (NumberFormatException ex) { return 0; }
        }
        return 0;
    }
}
