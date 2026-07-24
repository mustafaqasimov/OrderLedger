package com.order.projects.controller;

import com.order.projects.dto.request.OrderCreateRequest;
import com.order.projects.dto.request.OrderStatusUpdateRequest;
import com.order.projects.dto.response.OrderResponse;
import com.order.projects.dto.response.StatusHistoryResponse;
import com.order.projects.enums.OrderStatus;
import com.order.projects.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Endpoints for order management")
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "Create a new order", description = "Creates a new order with the provided details")
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody @Valid OrderCreateRequest request) {
        OrderResponse response = orderService.createOrder(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get order by ID", description = "Retrieves an order by its ID")
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id) {
        OrderResponse response = orderService.getOrderById(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get all orders", description = "Retrieves a list of all orders")
    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getAllOrders(
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {

        return ResponseEntity.ok(orderService.getAllOrders(pageable));
    }

    @Operation(summary = "Delete an order", description = "Deletes an order by its ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Update order status", description = "Updates the status of an existing order")
    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> updateStatus(
            @PathVariable Long id,
            @RequestBody @Valid OrderStatusUpdateRequest request) {

        orderService.updateStatus(id, request.getNewStatus());

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get order history", description = "Retrieves the history of an order by its ID")
    @GetMapping("/{id}/history")
    public ResponseEntity<List<StatusHistoryResponse>> getHistory(
            @PathVariable Long id) {

        return ResponseEntity.ok(orderService.getHistory(id));
    }
}
