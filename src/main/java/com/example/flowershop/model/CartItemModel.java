package com.example.flowershop.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity @Table(name="cart_items")
public class CartItemModel implements Identifiable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotNull @Min(1) private Integer quantity=1;
    @NotNull @ManyToOne(optional=false) @JoinColumn(name="cart_id") private CartModel cart;
    @NotNull @ManyToOne(optional=false) @JoinColumn(name="product_id") private ProductModel product;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Integer getQuantity(){return quantity;} public void setQuantity(Integer quantity){this.quantity=quantity;}
    public CartModel getCart(){return cart;} public void setCart(CartModel cart){this.cart=cart;}
    public ProductModel getProduct(){return product;} public void setProduct(ProductModel product){this.product=product;}
}
