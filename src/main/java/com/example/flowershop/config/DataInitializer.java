package com.example.flowershop.config;

import com.example.flowershop.model.CategoryModel;
import com.example.flowershop.model.ProductModel;
import com.example.flowershop.model.RoleModel;
import com.example.flowershop.model.UserModel;
import com.example.flowershop.repository.CategoryRepository;
import com.example.flowershop.repository.ProductRepository;
import com.example.flowershop.repository.RoleRepository;
import com.example.flowershop.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {
    private final RoleRepository roles;
    private final CategoryRepository categories;
    private final ProductRepository products;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    @Value("${app.bootstrap.admin-password}")
    private String adminPassword;
    @Value("${app.bootstrap.manager-password}")
    private String managerPassword;

    public DataInitializer(RoleRepository roles, CategoryRepository categories, ProductRepository products,
                           UserRepository users, PasswordEncoder encoder) {
        this.roles = roles;
        this.categories = categories;
        this.products = products;
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (adminPassword == null || adminPassword.isBlank() || managerPassword == null || managerPassword.isBlank()) {
            throw new IllegalStateException("ADMIN_PASSWORD and MANAGER_PASSWORD must be configured");
        }
        RoleModel userRole = role("ROLE_USER");
        RoleModel managerRole = role("ROLE_MANAGER");
        RoleModel adminRole = role("ROLE_ADMIN");

        CategoryModel bouquets = category("Букеты");
        CategoryModel roses = category("Розы");
        CategoryModel house = category("Комнатные растения");
        CategoryModel gifts = category("Подарочные наборы");

        if (products.count() == 0) {
            product("Букет «Нежность»", "Розовые розы и нежная зелень", "2490.00", 12, bouquets);
            product("Букет «Весна»", "Тюльпаны разных оттенков", "1990.00", 15, bouquets);
            product("Красные розы", "Классический букет из 15 роз", "2990.00", 10, roses);
            product("Букет «Орхидея»", "Срезанные белые орхидеи с эвкалиптом в нежной упаковке", "1790.00", 8, bouquets);
            product("Подарочный набор", "Цветы, открытка и сладкий подарок", "3490.00", 7, gifts);
        }

        // Update only the untouched original sample item; preserve its ID and stock.
        products.findByName("Орхидея")
                .filter(p -> "Комнатная орхидея в декоративном кашпо".equals(p.getDescription()))
                .ifPresent(p -> {
                    p.setName("Букет «Орхидея»");
                    p.setDescription("Срезанные белые орхидеи с эвкалиптом в нежной упаковке");
                    p.setCategory(bouquets);
                    products.save(p);
                });

        if (!users.existsByUsername("admin")) {
            UserModel admin = new UserModel();
            admin.setUsername("admin");
            admin.setEmail("admin@flowershop.ru");
            admin.setPassword(encoder.encode(adminPassword));
            admin.getRoles().add(adminRole);
            users.save(admin);
        }
        if (!users.existsByUsername("manager")) {
            UserModel manager = new UserModel();
            manager.setUsername("manager");
            manager.setEmail("manager@flowershop.ru");
            manager.setPassword(encoder.encode(managerPassword));
            manager.getRoles().add(managerRole);
            users.save(manager);
        }
    }

    private RoleModel role(String name) {
        return roles.findByName(name).orElseGet(() -> roles.save(new RoleModel(name)));
    }

    private CategoryModel category(String name) {
        return categories.findByName(name).orElseGet(() -> categories.save(new CategoryModel(name)));
    }

    private void product(String name, String description, String price, int quantity, CategoryModel category) {
        ProductModel p = new ProductModel();
        p.setName(name);
        p.setDescription(description);
        p.setPrice(new BigDecimal(price));
        p.setQuantity(quantity);
        p.setCategory(category);
        products.save(p);
    }
}
