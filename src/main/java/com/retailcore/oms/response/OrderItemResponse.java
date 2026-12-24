package com.retailcore.oms.response;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderItemResponse {

    private Long productId;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal subtotal;
}