package com.order.projects.service;

import com.order.projects.dto.request.OrderCreateRequest;
import com.order.projects.dto.request.OrderItemRequest;
import com.order.projects.dto.response.OrderResponse;
import com.order.projects.entity.Order;
import com.order.projects.entity.Product;
import com.order.projects.entity.User;
import com.order.projects.enums.ActiveStatus;
import com.order.projects.enums.OrderStatus;
import com.order.projects.enums.Role;
import com.order.projects.exception.error.InvalidOrderException;
import com.order.projects.exception.error.InvalidStatusException;
import com.order.projects.exception.error.ResourceNotFoundException;
import com.order.projects.mapper.OrderMapper;
import com.order.projects.mapper.StatusHistoryMapper;
import com.order.projects.repository.CouponRepository;
import com.order.projects.repository.OrderRepository;
import com.order.projects.repository.ProductRepository;
import com.order.projects.repository.StatusHistoryRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderMapper orderMapper;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private StatusHistoryRepository statusHistoryRepository;
    @Mock
    private StatusHistoryMapper statusHistoryMapper;
    @Mock
    private CouponRepository couponRepository;

    @InjectMocks
    private OrderService orderService;

    private User currentUser;

    @BeforeEach
    void setUpAuthenticatedUser() {
        currentUser = User.builder()
                .userName("alice")
                .email("alice@example.com")
                .password("hashed")
                .role(Role.ROLE_USER)
                .build();
        currentUser.setId(1L);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(currentUser, null, currentUser.getAuthorities())
        );
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    private Product product(Long id, String name, String price, int stock) {
        Product product = Product.builder()
                .productName(name)
                .description("desc")
                .price(new BigDecimal(price))
                .stock(stock)
                .build();
        product.setId(id);
        product.setActive(ActiveStatus.ACTIVE);
        return product;
    }

    @Test
    void createOrder_decrementsStockAndLocksEachProductRow() {
        Product product = product(10L, "Widget", "9.99", 5);

        when(productRepository.findByIdAndActiveForUpdate(10L, ActiveStatus.ACTIVE))
                .thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
        when(orderMapper.toResponse(any(Order.class))).thenReturn(new OrderResponse());

        OrderCreateRequest request = new OrderCreateRequest();
        request.setItems(List.of(item(10L, 2)));

        orderService.createOrder(request);

        assertThat(product.getStock()).isEqualTo(3);

        verify(productRepository).findByIdAndActiveForUpdate(10L, ActiveStatus.ACTIVE);
        verify(productRepository, never()).findByIdAndActive(any(), any());
        verify(orderRepository).save(argThat((Order o) -> o.getOrderItems().size() == 1));
    }

    @Test
    void createOrder_insufficientStock_throwsInvalidOrderException() {
        Product product = product(10L, "Widget", "9.99", 1);
        when(productRepository.findByIdAndActiveForUpdate(10L, ActiveStatus.ACTIVE))
                .thenReturn(Optional.of(product));

        OrderCreateRequest request = new OrderCreateRequest();
        request.setItems(List.of(item(10L, 5)));

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("Insufficient stock");

        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrder_duplicateProductInSameRequest_isRejected() {
        OrderCreateRequest request = new OrderCreateRequest();
        request.setItems(List.of(item(10L, 1), item(10L, 2)));

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessageContaining("Duplicate product");

        verifyNoInteractions(productRepository);
        verifyNoInteractions(orderRepository);
    }

    @Test
    void createOrder_productNotFound_throwsResourceNotFoundException() {
        when(productRepository.findByIdAndActiveForUpdate(99L, ActiveStatus.ACTIVE))
                .thenReturn(Optional.empty());

        OrderCreateRequest request = new OrderCreateRequest();
        request.setItems(List.of(item(99L, 1)));

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateStatus_createdToPaid_isAllowed() {
        Order order = existingOrderOwnedByCurrentUser(OrderStatus.CREATED);
        when(orderRepository.findByIdAndActiveAndUser(1L, ActiveStatus.ACTIVE, currentUser))
                .thenReturn(Optional.of(order));

        orderService.updateStatus(1L, OrderStatus.PAID);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
        verify(statusHistoryRepository).save(any());
    }

    @Test
    void updateStatus_completedToAnything_isRejected() {
        Order order = existingOrderOwnedByCurrentUser(OrderStatus.COMPLETED);
        when(orderRepository.findByIdAndActiveAndUser(1L, ActiveStatus.ACTIVE, currentUser))
                .thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateStatus(1L, OrderStatus.SHIPPED))
                .isInstanceOf(InvalidStatusException.class);
    }

    @Test
    void updateStatus_orderNotOwnedByCaller_throwsResourceNotFoundException() {
        when(orderRepository.findByIdAndActiveAndUser(1L, ActiveStatus.ACTIVE, currentUser))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.updateStatus(1L, OrderStatus.PAID))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteOrder_marksOrderCancelledAndInactive() {
        Order order = existingOrderOwnedByCurrentUser(OrderStatus.CREATED);
        when(orderRepository.findByIdAndActiveAndUser(1L, ActiveStatus.ACTIVE, currentUser))
                .thenReturn(Optional.of(order));

        orderService.deleteOrder(1L);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(order.getActive()).isEqualTo(ActiveStatus.INACTIVE);
        verify(statusHistoryRepository).save(any());
    }

    private Order existingOrderOwnedByCurrentUser(OrderStatus status) {
        Order order = new Order();
        order.setId(1L);
        order.setUser(currentUser);
        order.setStatus(status);
        order.setActive(ActiveStatus.ACTIVE);
        order.setTotalPrice(BigDecimal.TEN);
        return order;
    }

    private OrderItemRequest item(Long productId, int quantity) {
        return new OrderItemRequest(productId, quantity);
    }
}
