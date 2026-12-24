package com.retailcore.oms.controller;

import com.retailcore.oms.request.InventoryRequest;
import com.retailcore.oms.request.StockRequest;
import com.retailcore.oms.response.ApiResponse;
import com.retailcore.oms.response.InventoryResponse;
import com.retailcore.oms.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {
    private final InventoryService service;

    @PostMapping
    public ResponseEntity<ApiResponse<InventoryResponse>> create(@Valid @RequestBody InventoryRequest r) {
        return ResponseEntity.status(201).body(ApiResponse.ok(201, "Inventory created", service.create(r)));
    }

    @GetMapping("/{productId}")
    public ApiResponse<InventoryResponse> get(@PathVariable Long productId) {
        return ApiResponse.ok(200, "Inventory fetched", service.get(productId));
    }

    @GetMapping
    public ApiResponse<List<InventoryResponse>> all() {
        return ApiResponse.ok(200, "Inventories fetched", service.all());
    }

    @PatchMapping("/{productId}/add")
    public ApiResponse<InventoryResponse> add(@PathVariable Long productId, @Valid @RequestBody StockRequest r) {
        return ApiResponse.ok(200, "Stock added", service.add(productId, r.quantity()));
    }

    @PatchMapping("/{productId}/reduce")
    public ApiResponse<InventoryResponse> reduce(@PathVariable Long productId, @Valid @RequestBody StockRequest r) {
        return ApiResponse.ok(200, "Stock reduced", service.reduce(productId, r.quantity()));
    }

    @DeleteMapping("/{productId}")
    public ApiResponse<Void> delete(@PathVariable Long productId) {
        service.delete(productId);
        return ApiResponse.ok(200, "Inventory deleted", null);
    }
}
