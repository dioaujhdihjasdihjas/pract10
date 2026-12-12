package com.example.flowershop.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name="orders")
public class OrderModel implements Identifiable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private LocalDateTime createdAt;
    @NotBlank @Column(nullable=false) private String status="NEW";
    @Column(nullable=false) private BigDecimal total=BigDecimal.ZERO;
    @ManyToOne(optional=false) @JoinColumn(name="user_id") private UserModel user;
    @JsonIgnore @OneToMany(mappedBy="order",cascade=CascadeType.ALL,orphanRemoval=true) private List<OrderItemModel> items=new ArrayList<>();
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime createdAt){this.createdAt=createdAt;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
    public BigDecimal getTotal(){return total;} public void setTotal(BigDecimal total){this.total=total;}
    public UserModel getUser(){return user;} public void setUser(UserModel user){this.user=user;}
    public List<OrderItemModel> getItems(){return items;} public void setItems(List<OrderItemModel> items){this.items=items;}
}
