package com.retailcore.oms.response;

import com.retailcore.oms.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(Long orderId,Long customerId,OrderStatus status,BigDecimal totalAmount,LocalDateTime orderDate,List<OrderLineResponse> items) {}
