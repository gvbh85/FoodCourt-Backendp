package com.foodcourt.repository;

import com.foodcourt.entity.OrderItem;
import com.foodcourt.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    // Optional: fetch all items for a given order
    List<OrderItem> findByOrder(Order order);
}
