package com.retailcore.oms.controller;

import com.retailcore.oms.request.RoleRequest;
import com.retailcore.oms.response.ApiResponse;
import com.retailcore.oms.response.RoleResponse;
import com.retailcore.oms.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {
    private final RoleService service;

    @PostMapping
    public ResponseEntity<ApiResponse<RoleResponse>> create(@Valid @RequestBody RoleRequest r) {
        return ResponseEntity.status(201).body(ApiResponse.ok(201, "Role created", service.create(r)));
    }

    @GetMapping
    public ApiResponse<List<RoleResponse>> all() {
        return ApiResponse.ok(200, "Roles fetched", service.all());
    }
}
