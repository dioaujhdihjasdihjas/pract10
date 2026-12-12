package com.example.flowershop.controller;

import com.example.flowershop.model.ProductModel;
import com.example.flowershop.service.CategoryService;
import com.example.flowershop.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/manager/products")
public class ProductController {
    private final ProductService products;
    private final CategoryService categories;

    public ProductController(ProductService products, CategoryService categories) {
        this.products = products;
        this.categories = categories;
    }

    @GetMapping
    String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("products", q == null ? products.findAll() : products.search(q));
        return "products";
    }

    @GetMapping("/new")
    String create(Model model) {
        model.addAttribute("product", new ProductModel());
        model.addAttribute("categories", categories.findAll());
        return "product-form";
    }

    @PostMapping
    String save(@Valid @ModelAttribute("product") ProductModel product,
                BindingResult result,
                @RequestParam Long categoryId,
                Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categories.findAll());
            return "product-form";
        }
        product.setCategory(categories.findById(categoryId));
        products.save(product);
        return "redirect:/manager/products";
    }

    @GetMapping("/{id}/edit")
    String edit(@PathVariable Long id, Model model) {
        model.addAttribute("product", products.findById(id));
        model.addAttribute("categories", categories.findAll());
        return "product-form";
    }

    @PostMapping("/{id}/delete")
    String delete(@PathVariable Long id) {
        products.delete(id);
        return "redirect:/manager/products";
    }
}
