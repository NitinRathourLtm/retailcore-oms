package com.retailcore.oms.request;

import com.retailcore.oms.model.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull OrderStatus status) {}
