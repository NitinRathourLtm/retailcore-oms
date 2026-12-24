package com.retailcore.oms.exception;

import com.retailcore.oms.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> business(BusinessException e) {
        return ResponseEntity.status(e.status()).body(ApiResponse.fail(e.status().value(), e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> validation(MethodArgumentNotValidException e) {
        List<String> errors = e.getBindingResult().getFieldErrors().stream().map(x -> x.getField() + ": " + x.getDefaultMessage()).toList();
        return ResponseEntity.badRequest().body(new ApiResponse<>(false, 400, "Validation failed", null, errors));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, IllegalArgumentException.class, ArithmeticException.class})
    public ResponseEntity<ApiResponse<Void>> bad(Exception e) {
        return ResponseEntity.badRequest().body(ApiResponse.fail(400, "Invalid request"));
    }

    @ExceptionHandler(org.springframework.orm.ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ApiResponse<Void>> conflict(Exception e) {
        return ResponseEntity.status(409).body(ApiResponse.fail(409, "Concurrent update; retry request"));
    }
}
