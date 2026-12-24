package com.retailcore.oms.repo;

import com.retailcore.oms.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProductRepository extends JpaRepository<Product, Long> {}
