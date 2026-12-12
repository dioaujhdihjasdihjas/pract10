package com.example.flowershop.service;

import com.example.flowershop.model.ProductModel;
import com.example.flowershop.repository.ProductRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProductService extends BaseService<ProductModel> {
    private final ProductRepository products;
    public ProductService(ProductRepository products){super(products);this.products=products;}
    public List<ProductModel> search(String q){return products.findByNameContainingIgnoreCase(q);}
}
