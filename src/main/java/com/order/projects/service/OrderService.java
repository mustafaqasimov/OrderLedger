package com.order.projects.service;

import com.order.projects.dto.request.OrderCreateRequest;
import com.order.projects.dto.request.OrderItemRequest;
import com.order.projects.dto.response.OrderResponse;
import com.order.projects.dto.response.StatusHistoryResponse;
import com.order.projects.entity.*;
import com.order.projects.enums.ActiveStatus;
import com.order.projects.enums.OrderStatus;
import com.order.projects.exception.error.ResourceNotFoundException;
import com.order.projects.mapper.OrderMapper;
import com.order.projects.mapper.StatusHistoryMapper;
import com.order.projects.repository.OrderRepository;
import com.order.projects.repository.ProductRepository;
import com.order.projects.repository.StatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final StatusHistoryRepository statusHistoryRepository;
    private final StatusHistoryMapper statusHistoryMapper;

    @Transactional
    public OrderResponse createOrder(OrderCreateRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication.getPrincipal() instanceof User user)) {
            throw new AccessDeniedException("User is not authenticated");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BadCredentialsException("Order must contain at least one item");
        }
        Order order = new Order();
        order.setStatus(OrderStatus.CREATED);
        order.setUser(user);

        BigDecimal totalPrice = BigDecimal.ZERO;

        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderItemRequest itemRequest : request.getItems()) {

            Product product = productRepository.findByIdAndActive(itemRequest.getProductId(), ActiveStatus.ACTIVE)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

            if (product.getStock() < itemRequest.getQuantity()) {
                throw new BadCredentialsException("Insufficient stock");
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setUnitPrice(product.getPrice());

            BigDecimal lineTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(itemRequest.getQuantity()));

            totalPrice = totalPrice.add(lineTotal);

            product.setStock(product.getStock() - itemRequest.getQuantity());

            orderItem.setLineTotal(lineTotal);
            orderItems.add(orderItem);
        }
        order.setOrderItems(orderItems);
        order.setTotalPrice(totalPrice);
        order = orderRepository.save(order);

        StatusHistory history = new StatusHistory();
        history.setOrder(order);
        history.setOldStatus(null);
        history.setNewStatus(OrderStatus.CREATED);

        statusHistoryRepository.save(history);

        return orderMapper.toResponse(order);
    }

    public OrderResponse getOrderById(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication.getPrincipal() instanceof User user)) {
            throw new AccessDeniedException("User is not authenticated");
        }

        Order order = orderRepository.findByIdAndActiveAndUser(id, ActiveStatus.ACTIVE, user)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return orderMapper.toResponse(order);
    }

    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication.getPrincipal() instanceof User user)) {
            throw new AccessDeniedException("User is not authenticated");
        }
        return orderRepository.findAllByActiveAndUser(ActiveStatus.ACTIVE, user, pageable)
                .map(orderMapper::toResponse);
    }

    @Transactional
    public void deleteOrder(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication.getPrincipal() instanceof User user)) {
            throw new AccessDeniedException("User is not authenticated");
        }

        Order order = orderRepository.findByIdAndActiveAndUser(id, ActiveStatus.ACTIVE, user)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        order.setStatus(OrderStatus.CANCELLED);
        order.setActive(ActiveStatus.INACTIVE);
    }

    @Transactional
    public void updateStatus(Long orderId, OrderStatus newStatus) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication.getPrincipal() instanceof User user)) {
            throw new AccessDeniedException("User is not authenticated");
        }

        Order order = orderRepository
                .findByIdAndActiveAndUser(orderId, ActiveStatus.ACTIVE, user)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        OrderStatus oldStatus = order.getStatus();
        order.setStatus(newStatus);

        StatusHistory history = new StatusHistory();

        validateStatusTransition(oldStatus, newStatus);

        history.setOrder(order);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);

        statusHistoryRepository.save(history);
    }

    public List<StatusHistoryResponse> getHistory(Long orderId) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication.getPrincipal() instanceof User user)) {
            throw new AccessDeniedException("User is not authenticated");
        }

        Order order = orderRepository
                .findByIdAndActiveAndUser(orderId, ActiveStatus.ACTIVE, user)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        return statusHistoryRepository.findAllByOrder(order)
                .stream()
                .map(statusHistoryMapper::toResponse)
                .toList();
    }

    private void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        switch (currentStatus) {
        case CREATED:
                if (newStatus != OrderStatus.PAID && newStatus != OrderStatus.CANCELLED) {
                    throw new RuntimeException("Invalid status transition from CREATED to " + newStatus);
                }
                break;
            case PAID:
            if (newStatus != OrderStatus.SHIPPED && newStatus != OrderStatus.CANCELLED) {
                    throw new RuntimeException("Invalid status transition from PAID to " + newStatus);
                }
                break;
            case SHIPPED:
                if(newStatus != OrderStatus.COMPLETED) {
                    throw new RuntimeException("Cannot change status of shipped order");
                }
                break;
            case COMPLETED:
                throw new RuntimeException("Cannot change status of completed order");
            case CANCELLED:
                throw new RuntimeException("Cannot change status of cancelled order");
        }
    }
}
