package com.example.flowershop.service;

import com.example.flowershop.model.CategoryModel;
import com.example.flowershop.repository.CategoryRepository;
import org.springframework.stereotype.Service;

@Service public class CategoryService extends BaseService<CategoryModel> {
    public CategoryService(CategoryRepository r){super(r);}
}
