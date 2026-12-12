package com.example.flowershop.repository;

import com.example.flowershop.model.ProductModel;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends BaseRepository<ProductModel> {
    List<ProductModel> findByNameContainingIgnoreCase(String name);
    Optional<ProductModel> findByName(String name);
}
