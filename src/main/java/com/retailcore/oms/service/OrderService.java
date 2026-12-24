package com.retailcore.oms.service;

import com.retailcore.oms.exception.BusinessException;
import com.retailcore.oms.model.*;
import com.retailcore.oms.repo.CustomerRepository;
import com.retailcore.oms.repo.InventoryRepository;
import com.retailcore.oms.repo.OrderRepository;
import com.retailcore.oms.repo.ProductRepository;
import com.retailcore.oms.request.OrderLineRequest;
import com.retailcore.oms.request.OrderRequest;
import com.retailcore.oms.response.OrderLineResponse;
import com.retailcore.oms.response.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orders;
    private final CustomerRepository customers;
    private final ProductRepository products;
    private final InventoryRepository inventories;

    @Transactional
    public OrderResponse create(OrderRequest req) {
        Customer c = customers.findById(req.customerId()).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Customer not found"));
        if (!c.isStatus()) throw new BusinessException(HttpStatus.CONFLICT, "Customer inactive");
        Map<Long, Integer> grouped = new TreeMap<>();
        for (OrderLineRequest line : req.items()) {
            try {
                grouped.merge(line.productId(), line.quantity(), Math::addExact);
            } catch (ArithmeticException e) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Quantity overflow");
            }
        }
        Order order = new Order();
        order.setCustomerId(req.customerId());
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.CREATED);
        BigDecimal total = BigDecimal.ZERO;
        for (var entry : grouped.entrySet()) {
            Long id = entry.getKey();
            int qty = entry.getValue();
            Product p = products.findById(id).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Product not found: " + id));
            if (p.getPrice() == null || p.getPrice().signum() < 0)
                throw new BusinessException(HttpStatus.CONFLICT, "Invalid product price: " + id);
            Inventory i = inventories.lockByProductId(id).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Inventory not found: " + id));
            if (i.getQuantity() == null || i.getQuantity() < qty)
                throw new BusinessException(HttpStatus.CONFLICT, "Insufficient stock: " + id);
            i.setQuantity(i.getQuantity() - qty);
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProductId(id);
            item.setQuantity(qty);
            item.setPrice(p.getPrice());
            item.setSubtotal(p.getPrice().multiply(BigDecimal.valueOf(qty)));
            order.getOrderItems().add(item);
            total = total.add(item.getSubtotal());
        }
        order.setTotalAmount(total);
        return map(orders.saveAndFlush(order));
    }

    @Transactional(readOnly = true)
    public OrderResponse get(Long id) {
        return map(orders.findById(id).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Order not found")));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> all() {
        return orders.findAll().stream().map(this::map).toList();
    }

    @Transactional
    public OrderResponse status(Long id, OrderStatus next) {
        Order o = orders.lockById(id).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Order not found"));
        if (next == OrderStatus.CANCELLED)
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Use cancellation endpoint");
        Map<OrderStatus, Set<OrderStatus>> allowed = Map.of(
                OrderStatus.CREATED, Set.of(OrderStatus.CONFIRMED, OrderStatus.RESERVED),
                OrderStatus.RESERVED, Set.of(OrderStatus.CONFIRMED, OrderStatus.ROUTED),
                OrderStatus.CONFIRMED, Set.of(OrderStatus.PROCESSING, OrderStatus.ROUTED),
                OrderStatus.ROUTED, Set.of(OrderStatus.PROCESSING, OrderStatus.READY_FOR_PICKUP),
                OrderStatus.PROCESSING, Set.of(OrderStatus.SHIPPED, OrderStatus.READY_FOR_PICKUP),
                OrderStatus.SHIPPED, Set.of(OrderStatus.DELIVERED),
                OrderStatus.READY_FOR_PICKUP, Set.of(OrderStatus.COMPLETED),
                OrderStatus.DELIVERED, Set.of(OrderStatus.COMPLETED));
        if (!allowed.getOrDefault(o.getStatus(), Set.of()).contains(next))
            throw new BusinessException(HttpStatus.CONFLICT, "Invalid order status transition");
        o.setStatus(next);
        return map(o);
    }

    @Transactional
    public OrderResponse cancel(Long id) {
        Order o = orders.lockById(id).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Order not found"));
        if (!Set.of(OrderStatus.CREATED, OrderStatus.CONFIRMED, OrderStatus.RESERVED).contains(o.getStatus()))
            throw new BusinessException(HttpStatus.CONFLICT, "Order cannot be cancelled");
        List<OrderItem> lines = new ArrayList<>(o.getOrderItems());
        lines.sort(Comparator.comparing(OrderItem::getProductId));
        for (OrderItem line : lines) {
            Inventory i = inventories.lockByProductId(line.getProductId()).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Inventory not found"));
            try {
                i.setQuantity(Math.addExact(i.getQuantity(), line.getQuantity()));
            } catch (ArithmeticException e) {
                throw new BusinessException(HttpStatus.CONFLICT, "Stock overflow");
            }
        }
        o.setStatus(OrderStatus.CANCELLED);
        return map(o);
    }

    private OrderResponse map(Order o) {
        return new OrderResponse(o.getOrderId(), o.getCustomerId(), o.getStatus(), o.getTotalAmount(), o.getOrderDate(), o.getOrderItems().stream().map(i -> new OrderLineResponse(i.getProductId(), i.getQuantity(), i.getPrice(), i.getSubtotal())).toList());
    }
}
