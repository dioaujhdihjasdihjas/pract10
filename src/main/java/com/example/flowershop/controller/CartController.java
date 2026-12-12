package com.example.flowershop.controller;

import com.example.flowershop.model.CartModel;
import com.example.flowershop.service.CartService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService carts;

    public CartController(CartService carts) {
        this.carts = carts;
    }

    // Открытие корзины
    @GetMapping
    public String cart(
            Authentication auth,
            Model model
    ) {
        CartModel cart = carts.getOrCreate(auth.getName());

        model.addAttribute("cart", cart);

        return "cart";
    }

    // Добавление товара в корзину
    @PostMapping("/add/{productId}")
    public String add(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "1") int quantity,
            Authentication auth
    ) {
        carts.add(
                auth.getName(),
                productId,
                quantity
        );

        return "redirect:/cart";
    }

    // Удаление товара из корзины
    @PostMapping("/remove/{itemId}")
    public String remove(
            @PathVariable Long itemId,
            Authentication auth
    ) {
        carts.remove(auth.getName(), itemId);

        return "redirect:/cart";
    }
}
