package com.example.flowershop.controller;

import com.example.flowershop.api.ApiDtos.*;
import com.example.flowershop.service.ApiDataService;
import com.example.flowershop.service.ApiTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name="JWT-авторизация",description="Получение JWT для кнопки Authorize в Swagger. Пароли в ответ не включаются.")
public class ApiAuthController {
    private final ApiTokenService tokens;
    private final ApiDataService api;
    public ApiAuthController(ApiTokenService tokens, ApiDataService api) { this.tokens=tokens; this.api=api; }

    @PostMapping("/login")
    @Operation(summary="Получить JWT",description="Передайте логин и пароль. Скопируйте accessToken в Authorize → bearerAuth без слова Bearer. Срок действия токена — 30 минут по умолчанию.")
    @ApiResponses({@ApiResponse(responseCode="200",description="Токен выдан"),
                   @ApiResponse(responseCode="400",description="Неверный запрос",content=@Content(schema=@Schema(implementation=ApiError.class))),
                   @ApiResponse(responseCode="401",description="Неверный логин или пароль",content=@Content(schema=@Schema(implementation=ApiError.class)))})
    public TokenResponse login(@Valid @RequestBody LoginRequest request) { return tokens.login(request); }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary="Зарегистрировать покупателя",description="Создаёт пользователя только с ролью ROLE_USER. Затем получите JWT через login.")
    @ApiResponses({@ApiResponse(responseCode="201",description="Покупатель зарегистрирован"),
                   @ApiResponse(responseCode="400",description="Неверные данные",content=@Content(schema=@Schema(implementation=ApiError.class))),
                   @ApiResponse(responseCode="409",description="Логин или email занят",content=@Content(schema=@Schema(implementation=ApiError.class)))})
    public UserResponse register(@Valid @RequestBody RegisterRequest request) { return api.register(request); }
}
