package com.example.flowershop.controller;

import com.example.flowershop.api.ApiDtos.ApiError;
import com.example.flowershop.exception.ApiConflictException;
import com.example.flowershop.exception.ResourceNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    private ResponseEntity<ApiError> error(HttpStatus status, String code, String message, Map<String,String> details) {
        return ResponseEntity.status(status).body(new ApiError(status.value(),code,message,details));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ApiError> missing(ResourceNotFoundException exception) {
        return error(HttpStatus.NOT_FOUND,"NOT_FOUND",exception.getMessage(),Map.of());
    }

    @ExceptionHandler(ApiConflictException.class)
    ResponseEntity<ApiError> conflict(ApiConflictException exception) {
        return error(HttpStatus.CONFLICT,"CONFLICT",exception.getMessage(),Map.of());
    }

    @ExceptionHandler({DataIntegrityViolationException.class,OptimisticLockingFailureException.class})
    ResponseEntity<ApiError> databaseConflict(Exception exception) {
        return error(HttpStatus.CONFLICT,"CONFLICT",
                "Запись уже существует, используется другими записями или была изменена. Проверьте связи и повторите запрос.",Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> validation(MethodArgumentNotValidException exception) {
        Map<String,String> fields=new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(e -> fields.putIfAbsent(e.getField(),e.getDefaultMessage()));
        return error(HttpStatus.BAD_REQUEST,"VALIDATION_ERROR","Проверьте значения полей.",fields);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class,MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    ResponseEntity<ApiError> malformed(Exception exception) {
        return error(HttpStatus.BAD_REQUEST,"INVALID_REQUEST",
                "Неверный формат JSON, параметра или обязательного поля.",Map.of());
    }

    @ExceptionHandler({ConstraintViolationException.class,HandlerMethodValidationException.class})
    ResponseEntity<ApiError> constraints(Exception exception) {
        return error(HttpStatus.BAD_REQUEST,"VALIDATION_ERROR","Параметры запроса не соответствуют ограничениям.",Map.of());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ApiError> invalid(IllegalArgumentException exception) {
        return error(HttpStatus.BAD_REQUEST,"INVALID_REQUEST",exception.getMessage(),Map.of());
    }

    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ApiError> loginFailed(AuthenticationException exception) {
        return error(HttpStatus.UNAUTHORIZED,"UNAUTHORIZED","Неверный логин или пароль.",Map.of());
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ApiError> forbidden(AccessDeniedException exception) {
        return error(HttpStatus.FORBIDDEN,"FORBIDDEN","Недостаточно прав для этой операции.",Map.of());
    }
}
