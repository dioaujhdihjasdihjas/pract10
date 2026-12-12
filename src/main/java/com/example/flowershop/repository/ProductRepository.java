package com.example.flowershop.repository;

import com.example.flowershop.model.ProductModel;
import java.util.List;

public interface ProductRepository extends BaseRepository<ProductModel> {
    List<ProductModel> findByNameContainingIgnoreCase(String name);
}
