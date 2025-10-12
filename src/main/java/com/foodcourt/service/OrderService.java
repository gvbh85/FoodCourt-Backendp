package com.foodcourt.service;

import com.foodcourt.entity.Order;
import java.util.List;
import java.util.Map;

public interface OrderService {
    Order placeOrder(Long userId, Map<Long, Integer> items);
    List<Order> getOrdersByUser(Long userId);
    List<Order> getAllOrders();
}
