package com.retailcore.oms.controller;

import com.retailcore.oms.request.OrderRequest;
import com.retailcore.oms.request.StatusRequest;
import com.retailcore.oms.response.ApiResponse;
import com.retailcore.oms.response.OrderResponse;
import com.retailcore.oms.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService service;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> create(@Valid @RequestBody OrderRequest r) {
        return ResponseEntity.status(201).body(ApiResponse.ok(201, "Order created", service.create(r)));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(200, "Order fetched", service.get(id));
    }

    @GetMapping
    public ApiResponse<List<OrderResponse>> all() {
        return ApiResponse.ok(200, "Orders fetched", service.all());
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<OrderResponse> status(@PathVariable Long id, @Valid @RequestBody StatusRequest r) {
        return ApiResponse.ok(200, "Status updated", service.status(id, r.status()));
    }

    @PatchMapping("/{id}/cancel")
    public ApiResponse<OrderResponse> cancel(@PathVariable Long id) {
        return ApiResponse.ok(200, "Order cancelled", service.cancel(id));
    }
}
