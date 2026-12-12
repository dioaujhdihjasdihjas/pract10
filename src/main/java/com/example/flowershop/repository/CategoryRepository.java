package com.example.flowershop.repository;

import com.example.flowershop.model.CategoryModel;
import java.util.Optional;

public interface CategoryRepository extends BaseRepository<CategoryModel> {
    Optional<CategoryModel> findByName(String name);
}
