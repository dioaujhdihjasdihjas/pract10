package com.example.flowershop.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ApiDtos {
    private ApiDtos() {}

    public record LoginRequest(
            @NotBlank @Schema(example="admin") String username,
            @NotBlank @Size(max=72) @Schema(accessMode=Schema.AccessMode.WRITE_ONLY) String password) {}
    public record RegisterRequest(
            @NotBlank @Size(min=3,max=50) @Schema(example="customer") String username,
            @NotBlank @Email @Size(max=254) @Schema(example="customer@example.test") String email,
            @NotBlank @Size(min=6,max=72) @Schema(accessMode=Schema.AccessMode.WRITE_ONLY) String password) {}
    public record TokenResponse(String accessToken, String tokenType, long expiresIn, String username, Set<String> roles) {}
    public record ProductRequest(
            @NotBlank @Size(max=150) @Schema(example="Букет «Лето»") String name,
            @NotBlank @Size(max=1000) @Schema(example="Букет из свежих сезонных цветов") String description,
            @NotNull @DecimalMin("0.01") @Digits(integer=10,fraction=2) @Schema(example="2500.00") BigDecimal price,
            @NotNull @Min(0) @Schema(example="10") Integer quantity,
            @NotNull @Positive @Schema(example="1",description="ID существующей категории") Long categoryId) {}
    public record CategoryRequest(@NotBlank @Size(max=80) @Schema(example="Сезонные букеты") String name) {}
    public record RoleRequest(@NotBlank @Size(max=50) @Pattern(regexp="ROLE_[A-Z][A-Z0-9_]*")
                              @Schema(example="ROLE_AUDITOR",description="Имя роли с префиксом ROLE_") String name) {}
    public record UserCreateRequest(
            @NotBlank @Size(min=3,max=50) String username,
            @NotBlank @Email @Size(max=254) String email,
            @NotBlank @Size(min=6,max=72) @Schema(accessMode=Schema.AccessMode.WRITE_ONLY) String password,
            @Size(min=1) @Schema(description="ID ролей; если не переданы, назначается ROLE_USER") Set<@NotNull @Positive Long> roleIds) {}
    public record UserUpdateRequest(
            @NotBlank @Size(min=3,max=50) String username,
            @NotBlank @Email @Size(max=254) String email,
            @Size(min=6,max=72) @Schema(accessMode=Schema.AccessMode.WRITE_ONLY,description="Новый пароль; null сохраняет прежний") String password,
            @Size(min=1) @Schema(description="Новые роли; null сохраняет прежние") Set<@NotNull @Positive Long> roleIds) {}
    public record CartRequest(@NotNull @Positive @Schema(description="ID владельца; у пользователя может быть одна корзина") Long userId) {}
    public record CartItemRequest(
            @NotNull @Positive @Schema(description="ID корзины; при PUT не меняется") Long cartId,
            @NotNull @Positive Long productId,
            @NotNull @Min(1) @Schema(example="1",description="Не больше остатка товара") Integer quantity) {}
    public record OrderRequest(
            @NotNull @Positive Long userId,
            @NotBlank @Pattern(regexp="NEW|PROCESSING|COMPLETED|CANCELLED")
            @Schema(example="NEW",description="NEW, PROCESSING, COMPLETED или CANCELLED; сумма вычисляется по позициям") String status) {}
    public record OrderItemRequest(
            @NotNull @Positive @Schema(description="ID заказа; при PUT не меняется") Long orderId,
            @NotNull @Positive Long productId,
            @NotNull @Min(1) Integer quantity,
            @NotNull @DecimalMin("0.01") @Digits(integer=10,fraction=2) @Schema(example="2500.00") BigDecimal price) {}

    public record CategoryResponse(Long id, String name) {}
    public record RoleResponse(Long id, String name) {}
    public record ProductResponse(Long id, String name, String description, BigDecimal price, Integer quantity,
                                  CategoryResponse category, String imagePath) {}
    public record UserResponse(Long id, String username, String email, Set<RoleResponse> roles) {}
    public record CartItemResponse(Long id, Long cartId, Long productId, String productName,
                                   Integer quantity, BigDecimal price, BigDecimal subtotal) {}
    public record CartResponse(Long id, Long userId, String username, List<CartItemResponse> items, BigDecimal total) {}
    public record OrderItemResponse(Long id, Long orderId, Long productId, String productName,
                                    Integer quantity, BigDecimal price, BigDecimal subtotal) {}
    public record OrderResponse(Long id, Long userId, String username, LocalDateTime createdAt,
                                String status, BigDecimal total, List<OrderItemResponse> items) {}
    public record ApiError(int status, String error, String message, Map<String,String> details) {}
}
