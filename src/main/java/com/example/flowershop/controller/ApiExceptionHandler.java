package com.example.flowershop.controller;
import com.example.flowershop.exception.ResourceNotFoundException; import org.springframework.http.HttpStatus; import org.springframework.web.bind.MethodArgumentNotValidException; import org.springframework.web.bind.annotation.*; import java.util.Map;
@RestControllerAdvice public class ApiExceptionHandler {
 @ExceptionHandler(ResourceNotFoundException.class) @ResponseStatus(HttpStatus.NOT_FOUND) Map<String,String> missing(ResourceNotFoundException e){return Map.of("error",e.getMessage());}
 @ExceptionHandler({MethodArgumentNotValidException.class,IllegalArgumentException.class}) @ResponseStatus(HttpStatus.BAD_REQUEST) Map<String,String> invalid(Exception e){return Map.of("error",e.getMessage());}
}
