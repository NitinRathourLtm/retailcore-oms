package com.retailcore.oms.service;

import com.retailcore.oms.exception.BusinessException;
import com.retailcore.oms.model.Product;
import com.retailcore.oms.repo.ProductRepository;
import com.retailcore.oms.request.ProductRequest;
import com.retailcore.oms.response.ProductResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository repo;

    private ProductResponse map(Product p) {
        return new ProductResponse(p.getProductId(), p.getProductName(), p.getSku(), p.getDescription(), p.getStatus(), p.getPrice());
    }

    private void apply(Product p, ProductRequest r) {
        p.setProductName(r.productName());
        p.setSku(r.sku());
        p.setDescription(r.description());
        p.setStatus(r.status());
        p.setPrice(r.price());
    }

    @Transactional
    public ProductResponse create(ProductRequest r) {
        Product p = new Product();
        apply(p, r);
        p.setQuantity(0);
        return map(repo.save(p));
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long id) {
        return map(repo.findById(id).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Product not found")));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> all() {
        return repo.findAll().stream().map(this::map).toList();
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest r) {
        Product p = repo.findById(id).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Product not found"));
        apply(p, r);
        return map(p);
    }

    @Transactional
    public void delete(Long id) {
        Product p = repo.findById(id).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Product not found"));
        if (p.getInventory() != null)
            throw new BusinessException(HttpStatus.CONFLICT, "Delete inventory before product");
        repo.delete(p);
    }
}
