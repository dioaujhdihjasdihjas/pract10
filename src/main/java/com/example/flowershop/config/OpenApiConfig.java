package com.example.flowershop.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI flowerShopApi() {
        return new OpenAPI().info(new Info().title("FlowerShop REST API").version("2.0")
                .description("""
                        Практическая работа №6. Восемь сущностей: товары, категории, роли, пользователи,
                        корзины, позиции корзин, заказы и позиции заказов. В БД также есть таблица user_roles.
                        Для авторизации выполните POST /api/auth/login и вставьте accessToken в кнопку
                        Authorize → bearerAuth без слова Bearer. JWT действует 30 минут по умолчанию.
                        ROLE_ADMIN выполняет все CRUD-операции; ROLE_MANAGER изменяет товары и категории.
                        Покупатель может получить свой JWT и оформить собственную корзину через checkout.
                        GET товаров/категорий, регистрация, login и health доступны без токена.
                        В связанных объектах передавайте ID в полях categoryId, userId, cartId, orderId,
                        productId и roleIds. Сумма заказа вычисляется сервером по его позициям.
                        Ответы ошибок: 400 — неверные данные, 401 — нет действующего JWT,
                        403 — недостаточно прав, 404 — запись не найдена, 409 — конфликт данных/связей.
                        HTTP и HTTPS выбираются конфигурацией запуска; Swagger использует текущий адрес сервера.
                        """))
                .components(new Components().addSecuritySchemes("bearerAuth",new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")
                        .description("JWT из POST /api/auth/login. Вставьте только значение accessToken.")));
    }
}
