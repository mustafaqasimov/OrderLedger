package com.order.projects.service;

import com.order.projects.dto.request.OrderCreateRequest;
import com.order.projects.dto.request.OrderItemRequest;
import com.order.projects.dto.response.OrderResponse;
import com.order.projects.dto.response.StatusHistoryResponse;
import com.order.projects.entity.*;
import com.order.projects.enums.ActiveStatus;
import com.order.projects.enums.OrderStatus;
import com.order.projects.exception.error.InvalidCouponException;
import com.order.projects.exception.error.InvalidOrderException;
import com.order.projects.exception.error.InvalidStatusException;
import com.order.projects.exception.error.ResourceNotFoundException;
import com.order.projects.mapper.OrderMapper;
import com.order.projects.mapper.StatusHistoryMapper;
import com.order.projects.repository.CouponRepository;
import com.order.projects.repository.OrderRepository;
import com.order.projects.repository.ProductRepository;
import com.order.projects.repository.StatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static com.order.projects.enums.OrderStatus.CANCELLED;

@Service
@RequiredArgsConstructor
@Log4j2
public class OrderService {

    private final OrderMapper orderMapper;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final StatusHistoryRepository statusHistoryRepository;
    private final StatusHistoryMapper statusHistoryMapper;
    private final CouponRepository couponRepository;

    @Transactional
    public OrderResponse createOrder(OrderCreateRequest request) {
        User user = getAuthenticatedUser();
        log.info("Creating order for user: {}", user.getId());

        validateNoDuplicateProducts(request.getItems());

        Order order = new Order();
        order.setStatus(OrderStatus.CREATED);
        order.setUser(user);

        BigDecimal totalPrice = BigDecimal.ZERO;

        List<OrderItem> orderItems = new ArrayList<>();

        List<OrderItemRequest> sortedItems = request.getItems().stream()
                .sorted(Comparator.comparing(OrderItemRequest::getProductId))
                .toList();

        for (OrderItemRequest itemRequest : sortedItems) {

            Product product = productRepository
                    .findByIdAndActiveForUpdate(itemRequest.getProductId(), ActiveStatus.ACTIVE)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

            if (product.getStock() < itemRequest.getQuantity()) {
                log.warn("Order creation rejected — insufficient stock for product: {}", product.getProductName());
                throw new InvalidOrderException("Insufficient stock for product: " + product.getProductName());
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
        totalPrice = applyCoupon(request.getCouponCode(), totalPrice);
        order.setOrderItems(orderItems);
        order.setTotalPrice(totalPrice);
        order = orderRepository.save(order);

        StatusHistory history = new StatusHistory();
        history.setOrder(order);
        history.setOldStatus(null);
        history.setNewStatus(OrderStatus.CREATED);

        statusHistoryRepository.save(history);
        log.info("Order created successfully: {}", order.getId());

        return orderMapper.toResponse(order);
    }

    public OrderResponse getOrderById(Long id) {
        User user = getAuthenticatedUser();

        Order order = orderRepository.findByIdAndActiveAndUser(id, ActiveStatus.ACTIVE, user)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        log.info("Order retrieved successfully: {}", order.getId());
        return orderMapper.toResponse(order);
    }

    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        User user = getAuthenticatedUser();
        return orderRepository.findAllByActiveAndUser(ActiveStatus.ACTIVE, user, pageable)
                .map(orderMapper::toResponse);
    }

    @Transactional
    public void deleteOrder(Long id) {
        User user = getAuthenticatedUser();

        Order order = orderRepository.findByIdAndActiveAndUser(id, ActiveStatus.ACTIVE, user)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        log.info("Order retrieved for cancellation: {}", order.getId());

        order.setStatus(OrderStatus.CANCELLED);
        order.setActive(ActiveStatus.INACTIVE);

        StatusHistory history = new StatusHistory();
        history.setOrder(order);
        history.setOldStatus(order.getStatus());
        history.setNewStatus(OrderStatus.CANCELLED);

        statusHistoryRepository.save(history);
    }

    @Transactional
    public void updateStatus(Long orderId, OrderStatus newStatus) {
        User user = getAuthenticatedUser();

        Order order = orderRepository
                .findByIdAndActiveAndUser(orderId, ActiveStatus.ACTIVE, user)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        log.info("Order status update requested: {}", order.getId());
        OrderStatus oldStatus = order.getStatus();
        order.setStatus(newStatus);

        StatusHistory history = new StatusHistory();

        validateStatusTransition(oldStatus, newStatus);

        history.setOrder(order);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);

        statusHistoryRepository.save(history);
        log.info("Order status updated: {}", order.getId());
    }

    public List<StatusHistoryResponse> getHistory(Long orderId) {
        User user = getAuthenticatedUser();

        Order order = orderRepository
                .findByIdAndActiveAndUser(orderId, ActiveStatus.ACTIVE, user)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        log.info("Retrieving status history for order: {}", order.getId());

        return statusHistoryRepository.findAllByOrder(order)
                .stream()
                .map(statusHistoryMapper::toResponse)
                .toList();
    }

    private void validateNoDuplicateProducts(List<OrderItemRequest> items) {
        long distinctProductCount = items.stream()
                .map(OrderItemRequest::getProductId)
                .distinct()
                .count();

        if (distinctProductCount != items.size()) {
            throw new InvalidOrderException(
                    "Duplicate product in order — each product must appear only once. " +
                            "Combine quantities into a single line item instead.");
        }
    }

    private void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        switch (currentStatus) {
            case CREATED:
                if (newStatus != OrderStatus.PAID && newStatus != CANCELLED) {
                    throw new InvalidStatusException("Invalid status transition from CREATED to " + newStatus);
                }
                break;
            case PAID:
                if (newStatus != OrderStatus.SHIPPED && newStatus != CANCELLED) {
                    throw new InvalidStatusException("Invalid status transition from PAID to " + newStatus);
                }
                break;
            case SHIPPED:
                if(newStatus != OrderStatus.COMPLETED) {
                    throw new InvalidStatusException("Cannot change status of shipped order");
                }
                break;
            case COMPLETED:
                throw new InvalidStatusException("Cannot change status of completed order");
            case CANCELLED:
                throw new InvalidStatusException("Cannot change status of cancelled order");
        }
    }

    private User getAuthenticatedUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication.getPrincipal() instanceof User user)) {
            throw new AccessDeniedException("User is not authenticated");
        }

        return user;
    }

    private BigDecimal applyCoupon(String couponCode, BigDecimal totalPrice) {

        if (couponCode == null || couponCode.isBlank()) {
            return totalPrice;
        }

        Coupon coupon = couponRepository.findByCode(couponCode)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));

        validateCoupon(coupon);

        BigDecimal finalPrice = totalPrice.subtract(coupon.getDiscountAmount());

        if (finalPrice.compareTo(BigDecimal.ZERO) < 0) {
            finalPrice = BigDecimal.ZERO;
        }

        coupon.setUsedCount(coupon.getUsedCount() + 1);

        return finalPrice;
    }

    private void validateCoupon(Coupon coupon) {

        if (coupon.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new InvalidCouponException("Coupon has expired");
        }

        if (coupon.getUsedCount() >= coupon.getMaxUsage()) {
            throw new InvalidCouponException("Coupon usage limit exceeded");
        }

        if (coupon.getActive() == ActiveStatus.INACTIVE) {
            throw new InvalidCouponException("Coupon is inactive");
        }
    }
}
