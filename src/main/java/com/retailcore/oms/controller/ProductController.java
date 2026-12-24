package com.retailcore.oms.controller;

import com.retailcore.oms.request.ProductRequest;
import com.retailcore.oms.response.ApiResponse;
import com.retailcore.oms.response.ProductResponse;
import com.retailcore.oms.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService service;

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> create(@Valid @RequestBody ProductRequest r) {
        return ResponseEntity.status(201).body(ApiResponse.ok(201, "Product created", service.create(r)));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProductResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(200, "Product fetched", service.get(id));
    }

    @GetMapping
    public ApiResponse<List<ProductResponse>> all() {
        return ApiResponse.ok(200, "Products fetched", service.all());
    }

    @PutMapping("/{id}")
    public ApiResponse<ProductResponse> update(@PathVariable Long id, @Valid @RequestBody ProductRequest r) {
        return ApiResponse.ok(200, "Product updated", service.update(id, r));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok(200, "Product deleted", null);
    }
}
