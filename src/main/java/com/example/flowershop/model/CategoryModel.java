package com.example.flowershop.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="categories")
public class CategoryModel implements Identifiable {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Size(max=80) @Column(nullable=false,unique=true)
    private String name;
    @JsonIgnore @OneToMany(mappedBy="category")
    private List<ProductModel> products = new ArrayList<>();
    public CategoryModel(){}
    public CategoryModel(String name){this.name=name;}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public List<ProductModel> getProducts(){return products;} public void setProducts(List<ProductModel> products){this.products=products;}
}
