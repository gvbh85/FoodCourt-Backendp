package com.foodcourt.repository;

import com.foodcourt.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    // Standard CRUD operations are enough for now
}
