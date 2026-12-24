package com.retailcore.oms.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class StockUpdateRequest {
    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than zero")
    private Integer quantity;
}
