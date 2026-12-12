package com.example.flowershop.controller;
import com.example.flowershop.model.CartModel; import com.example.flowershop.service.CartService; import io.swagger.v3.oas.annotations.tags.Tag; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/carts") @Tag(name="Корзины",description="CRUD-операции корзин") public class CartRestController extends BaseApiController<CartModel>{private final CartService service;public CartRestController(CartService service){this.service=service;}protected CartService service(){return service;}}
