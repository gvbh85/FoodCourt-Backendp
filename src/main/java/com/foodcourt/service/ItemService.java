package com.foodcourt.service;

import java.util.List;
import com.foodcourt.entity.Item;

public interface ItemService {
    List<Item> getAllItems();
    Item addItem(Item item);
    void deleteItem(Long id);
    Item updateItem(Long id, Item item);
}
