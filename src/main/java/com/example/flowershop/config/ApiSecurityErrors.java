package com.example.flowershop.config;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public final class ApiSecurityErrors {
    private ApiSecurityErrors() {}
    public static void unauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(401);
        response.setHeader("WWW-Authenticate","Bearer");
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"status\":401,\"error\":\"UNAUTHORIZED\",\"message\":\"Требуется действующий JWT-токен.\",\"details\":{}}");
    }
    public static void forbidden(HttpServletResponse response) throws IOException {
        response.setStatus(403);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"status\":403,\"error\":\"FORBIDDEN\",\"message\":\"Недостаточно прав для этой операции.\",\"details\":{}}");
    }
}
