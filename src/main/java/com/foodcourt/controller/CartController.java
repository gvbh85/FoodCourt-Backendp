package com.foodcourt.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.foodcourt.entity.CartItem;
import com.foodcourt.service.CartService;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @GetMapping("/{userId}")
    public List<CartItem> getCart(@PathVariable Long userId) {
        return cartService.getUserCart(userId);
    }

    @PostMapping("/{userId}/add")
    public CartItem addToCart(
            @PathVariable Long userId,
            @RequestParam Long itemId,
            @RequestParam int quantity) {
        return cartService.addItemToCart(userId, itemId, quantity);
    }

    @DeleteMapping("/{userId}/remove/{itemId}")
    public void removeFromCart(@PathVariable Long userId, @PathVariable Long itemId) {
        cartService.removeItemFromCart(userId, itemId);
    }

    @DeleteMapping("/{userId}/clear")
    public void clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
    }
}
