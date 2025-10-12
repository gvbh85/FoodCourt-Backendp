package com.foodcourt.repository;

import com.foodcourt.entity.Order;
import com.foodcourt.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser(User user); // ✅ fetch orders for a specific user
}
