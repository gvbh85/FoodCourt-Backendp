package com.foodcourt.service;

import com.foodcourt.entity.*;
import com.foodcourt.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepo;

    @Autowired
    private OrderItemRepository orderItemRepo;

    @Autowired
    private CartItemRepository cartItemRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private ItemRepository itemRepo;

    @Override
    public Order placeOrder(Long userId, Map<Long, Integer> items) {

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = new Order();
        order.setUser(user);
        order.setStatus("PLACED");
        order.setOrderDate(new Date());

        List<OrderItem> orderItems = new ArrayList<>();
        double total = 0;

        for (Map.Entry<Long, Integer> entry : items.entrySet()) {
            Long itemId = entry.getKey();
            Integer quantity = entry.getValue();

            Item item = itemRepo.findById(itemId)
                    .orElseThrow(() -> new RuntimeException("Item not found with id: " + itemId));

            OrderItem orderItem = new OrderItem();
            orderItem.setItem(item);
            orderItem.setQuantity(quantity);
            orderItem.setPrice(item.getPrice() * quantity);
            orderItem.setOrder(order);

            total += orderItem.getPrice();
            orderItems.add(orderItem);
        }

        order.setOrderItems(orderItems); // important for bidirectional mapping
        order.setTotalAmount(total);
        order.setDetails("Order for user: " + user.getUsername());

        // Save order first
        Order savedOrder = orderRepo.save(order);

        // Save each order item
        for (OrderItem oi : orderItems) {
            orderItemRepo.save(oi);
        }

        // Clear cart after placing order
        cartItemRepo.deleteByUserId(userId);

        return savedOrder;
    }

    @Override
    public List<Order> getOrdersByUser(Long userId) {
        return orderRepo.findByUserId(userId);
    }

    @Override
    public List<Order> getAllOrders() {
        return orderRepo.findAll();
    }
}