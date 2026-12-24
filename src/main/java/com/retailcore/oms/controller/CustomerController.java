package com.retailcore.oms.controller;


import com.retailcore.oms.request.CustomerRequest;
import com.retailcore.oms.response.ApiResponse;
import com.retailcore.oms.response.CustomerResponse;
import com.retailcore.oms.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService service;

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> create(@Valid @RequestBody CustomerRequest r) {
        return ResponseEntity.status(201).body(ApiResponse.ok(201, "Customer created", service.create(r)));
    }

    @GetMapping("/{id}")
    public ApiResponse<CustomerResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(200, "Customer fetched", service.get(id));
    }

    @GetMapping
    public ApiResponse<List<CustomerResponse>> all() {
        return ApiResponse.ok(200, "Customers fetched", service.all());
    }

    @PutMapping("/{id}")
    public ApiResponse<CustomerResponse> update(@PathVariable Long id, @Valid @RequestBody CustomerRequest r) {
        return ApiResponse.ok(200, "Customer updated", service.update(id, r));
    }
}
