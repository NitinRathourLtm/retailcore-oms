package com.retailcore.oms.response;

import java.math.BigDecimal;

public record ProductResponse(Long productId,String productName,String sku,String description,String status,BigDecimal price) {}
