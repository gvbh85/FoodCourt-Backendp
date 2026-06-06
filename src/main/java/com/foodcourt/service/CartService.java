package com.foodcourt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.foodcourt.entity.CartItem;
import com.foodcourt.entity.Item;
import com.foodcourt.entity.User;
import com.foodcourt.repository.CartItemRepository;
import com.foodcourt.repository.ItemRepository;
import com.foodcourt.repository.UserRepository;

@Service
public class CartService {

    @Autowired
    private CartItemRepository cartRepo;

    @Autowired
    private ItemRepository itemRepo;

    @Autowired
    private UserRepository userRepo;

    public List<CartItem> getUserCart(Long userId) {
        return cartRepo.findByUserId(userId);
    }

    public CartItem addItemToCart(Long userId, Long itemId, int quantity) {
        CartItem cartItem = cartRepo.findByUserIdAndItemId(userId, itemId)
                .orElse(new CartItem());

        User user = userRepo.findById(userId).orElseThrow();
        Item item = itemRepo.findById(itemId).orElseThrow();

        cartItem.setUser(user);
        cartItem.setItem(item);

        // if new, set initial quantity
        if (cartItem.getQuantity() == 0) {
            cartItem.setQuantity(quantity);
        } else {
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
        }

        return cartRepo.save(cartItem);
    }

    public void removeItemFromCart(Long userId, Long itemId) {
        cartRepo.findByUserIdAndItemId(userId, itemId)
                .ifPresent(cartRepo::delete);
    }

    public void clearCart(Long userId) {
        cartRepo.deleteByUserId(userId);
    }
}
