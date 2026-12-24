package com.retailcore.oms.service;

import com.retailcore.oms.exception.BusinessException;
import com.retailcore.oms.model.Inventory;
import com.retailcore.oms.model.Product;
import com.retailcore.oms.repo.InventoryRepository;
import com.retailcore.oms.repo.ProductRepository;
import com.retailcore.oms.request.InventoryRequest;
import com.retailcore.oms.response.InventoryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {
    private final InventoryRepository inventories;
    private final ProductRepository products;

    public InventoryResponse map(Inventory i) {
        return new InventoryResponse(i.getInventoryId(), i.getProduct().getProductId(), i.getQuantity(), i.getVersion());
    }

    @Transactional
    public InventoryResponse create(InventoryRequest req) {
        Product p = products.findById(req.productId()).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Product not found"));
        if (inventories.existsByProduct_ProductId(req.productId()))
            throw new BusinessException(HttpStatus.CONFLICT, "Inventory already exists");
        Inventory i = new Inventory();
        i.setProduct(p);
        i.setQuantity(req.quantity());
        return map(inventories.saveAndFlush(i));
    }

    @Transactional(readOnly = true)
    public InventoryResponse get(Long id) {
        return map(inventories.findByProduct_ProductId(id).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Inventory not found")));
    }

    @Transactional(readOnly = true)
    public List<InventoryResponse> all() {
        return inventories.findAll().stream().map(this::map).toList();
    }

    @Transactional
    public InventoryResponse add(Long id, int qty) {
        return change(id, qty);
    }

    @Transactional
    public InventoryResponse reduce(Long id, int qty) {
        return change(id, -qty);
    }

    private InventoryResponse change(Long id, int delta) {
        if (delta == 0) throw new BusinessException(HttpStatus.BAD_REQUEST, "Quantity must be positive");
        Inventory i = inventories.lockByProductId(id).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Inventory not found"));
        int next;
        try {
            next = Math.addExact(i.getQuantity(), delta);
        } catch (ArithmeticException ex) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Quantity overflow");
        }
        if (next < 0) throw new BusinessException(HttpStatus.CONFLICT, "Insufficient stock");
        i.setQuantity(next);
        return map(inventories.saveAndFlush(i));
    }

    @Transactional
    public void delete(Long id) {
        Inventory i = inventories.lockByProductId(id).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Inventory not found"));
        inventories.delete(i);
    }
}
