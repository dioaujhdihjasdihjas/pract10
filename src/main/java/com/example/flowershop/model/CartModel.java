package com.example.flowershop.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "carts")
public class CartModel implements Identifiable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", unique = true)
    private UserModel user;

    @JsonIgnore
    @OneToMany(
            mappedBy = "cart",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<CartItemModel> items = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UserModel getUser() {
        return user;
    }

    public void setUser(UserModel user) {
        this.user = user;
    }

    public List<CartItemModel> getItems() {
        return items;
    }

    public void setItems(List<CartItemModel> items) {
        this.items = items;
    }

    // Общая стоимость всех товаров в корзине
    @Transient
    public BigDecimal getTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (CartItemModel item : items) {

            if (item.getProduct() != null
                    && item.getProduct().getPrice() != null
                    && item.getQuantity() != null) {

                BigDecimal itemTotal = item.getProduct()
                        .getPrice()
                        .multiply(
                                BigDecimal.valueOf(item.getQuantity())
                        );

                total = total.add(itemTotal);
            }
        }

        return total;
    }
}