package com.example.flowershop.controller;

import com.example.flowershop.service.OrderService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orders;

    public OrderController(OrderService orders) {
        this.orders = orders;
    }

    // Страница "Мои заказы"
    @GetMapping
    public String orders(
            Authentication auth,
            Model model
    ) {
        model.addAttribute(
                "orders",
                orders.byUser(auth.getName())
        );

        return "orders";
    }

    // Оформление заказа
    @PostMapping("/checkout")
    public String checkout(
            Authentication auth
    ) {
        orders.checkout(auth.getName());

        return "redirect:/orders";
    }
}