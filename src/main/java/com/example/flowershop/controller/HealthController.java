package com.example.flowershop.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class HealthController {
    private final JdbcTemplate jdbc;

    public HealthController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/health")
    @io.swagger.v3.oas.annotations.Operation(summary="Проверить готовность приложения и БД", description="Выполняет SELECT 1. Доступно без авторизации; статус UP подтверждает доступ к базе.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="200", description="Приложение и база готовы")
    public Map<String, String> health() {
        jdbc.queryForObject("SELECT 1", Integer.class);
        return Map.of("status", "UP");
    }
}
