package com.example.flowershop.controller;

import com.example.flowershop.model.ProductModel;
import com.example.flowershop.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Товары", description = "CRUD и поиск цветов")
public class ProductRestController {

    private final ProductService products;

    public ProductRestController(ProductService products) {
        this.products = products;
    }

    @GetMapping
    @Operation(summary = "Список или поиск товаров")
    public List<ProductModel> all(
            @RequestParam(required = false) String q) {

        return q == null
                ? products.findAll()
                : products.search(q);
    }

    @GetMapping("/{id}")
    public ProductModel one(@PathVariable Long id) {
        return products.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductModel create(
            @Valid @RequestBody ProductModel p) {

        return products.save(p);
    }

    @PutMapping("/{id}")
    public ProductModel update(
            @PathVariable Long id,
            @Valid @RequestBody ProductModel p) {

        p.setId(id);
        return products.save(p);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        products.delete(id);
    }
}