package com.civicconnect.exception;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ApiException.class)
    ResponseEntity<Map<String,Object>> api(ApiException ex){return ResponseEntity.status(ex.getStatus()).body(Map.of("error",ex.getMessage()));}
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String,Object>> validation(MethodArgumentNotValidException ex){
        String msg=ex.getBindingResult().getFieldErrors().stream().findFirst().map(e->e.getDefaultMessage()).orElse("Validation failed");
        return ResponseEntity.badRequest().body(Map.of("error",msg));
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Map<String,Object>> unreadable(HttpMessageNotReadableException ex){
        return ResponseEntity.badRequest().body(Map.of("error","Request body is missing or invalid"));
    }
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    ResponseEntity<Map<String,Object>> unsupportedMediaType(HttpMediaTypeNotSupportedException ex){
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(Map.of("error","Unsupported content type"));
    }
    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<Map<String,Object>> constraint(ConstraintViolationException ex){return ResponseEntity.badRequest().body(Map.of("error",ex.getMessage()));}
    @ExceptionHandler(Exception.class)
    ResponseEntity<Map<String,Object>> other(Exception ex){return ResponseEntity.status(500).body(Map.of("error","Internal server error"));}
}
