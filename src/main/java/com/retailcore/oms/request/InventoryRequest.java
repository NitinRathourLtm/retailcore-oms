package com.retailcore.oms.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record InventoryRequest(@NotNull @Positive Long productId, @NotNull @Min(0) Integer quantity) {}
