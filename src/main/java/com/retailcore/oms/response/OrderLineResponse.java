package com.retailcore.oms.response;

import java.math.BigDecimal;

public record OrderLineResponse(Long productId,Integer quantity,BigDecimal price,BigDecimal subtotal) {}
