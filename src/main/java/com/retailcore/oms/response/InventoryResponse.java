package com.retailcore.oms.response;

public record InventoryResponse(Long inventoryId, Long productId, Integer quantity, Long version) {
}
