package com.example.flowershop.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name="products")
public class ProductModel implements Identifiable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Size(max=150) @Column(nullable=false,unique=true)
    private String name;
    @NotBlank @Size(max=1000)
    private String description;
    @NotNull @DecimalMin("0.01")
    private BigDecimal price;
    @NotNull @Min(0)
    private Integer quantity;
    @ManyToOne(optional=false) @JoinColumn(name="category_id",nullable=false)
    private CategoryModel category;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getDescription(){return description;} public void setDescription(String description){this.description=description;}
    public BigDecimal getPrice(){return price;} public void setPrice(BigDecimal price){this.price=price;}
    public Integer getQuantity(){return quantity;} public void setQuantity(Integer quantity){this.quantity=quantity;}
    public CategoryModel getCategory(){return category;} public void setCategory(CategoryModel category){this.category=category;}
    @Transient
    public String getImagePath() {
        String image = switch (name == null ? "" : name) {
            case "Букет «Весна»" -> "spring";
            case "Красные розы" -> "red-roses";
            case "Орхидея", "Букет «Орхидея»" -> "orchid-bouquet";
            case "Подарочный набор" -> "gift-set";
            default -> "tenderness";
        };
        return "/images/products/" + image + ".jpg";
    }
}
