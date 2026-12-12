package com.example.flowershop.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity @Table(name="order_items")
public class OrderItemModel implements Identifiable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotNull @Min(1) private Integer quantity;
    @NotNull @DecimalMin("0.01") private BigDecimal price;
    @ManyToOne(optional=false) @JoinColumn(name="order_id") private OrderModel order;
    @ManyToOne(optional=false) @JoinColumn(name="product_id") private ProductModel product;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Integer getQuantity(){return quantity;} public void setQuantity(Integer quantity){this.quantity=quantity;}
    public BigDecimal getPrice(){return price;} public void setPrice(BigDecimal price){this.price=price;}
    public OrderModel getOrder(){return order;} public void setOrder(OrderModel order){this.order=order;}
    public ProductModel getProduct(){return product;} public void setProduct(ProductModel product){this.product=product;}
}
