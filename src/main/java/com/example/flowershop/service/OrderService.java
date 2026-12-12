package com.example.flowershop.service;

import com.example.flowershop.model.*;
import com.example.flowershop.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService extends BaseService<OrderModel> {
    private final OrderRepository orders; private final CartService carts; private final ProductService products;
    public OrderService(OrderRepository orders, CartService carts, ProductService products){super(orders);this.orders=orders;this.carts=carts;this.products=products;}
    @Transactional
    public OrderModel checkout(String username){
        CartModel cart=carts.getOrCreate(username);
        if(cart.getItems().isEmpty()) throw new IllegalArgumentException("Корзина пуста");
        OrderModel order=new OrderModel(); order.setUser(cart.getUser()); order.setCreatedAt(LocalDateTime.now()); order.setStatus("NEW");
        BigDecimal total=BigDecimal.ZERO;
        for(CartItemModel ci: cart.getItems()){
            ProductModel p=products.findById(ci.getProduct().getId());
            if(p.getQuantity()<ci.getQuantity()) throw new IllegalArgumentException("Недостаточно товара: "+p.getName());
            p.setQuantity(p.getQuantity()-ci.getQuantity()); products.save(p);
            OrderItemModel oi=new OrderItemModel(); oi.setOrder(order); oi.setProduct(p); oi.setQuantity(ci.getQuantity()); oi.setPrice(p.getPrice());
            order.getItems().add(oi); total=total.add(p.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())));
        }
        order.setTotal(total); OrderModel saved=orders.save(order); carts.clear(cart); return saved;
    }
    public List<OrderModel> byUser(String username){return orders.findByUserUsernameOrderByCreatedAtDesc(username);}
}
