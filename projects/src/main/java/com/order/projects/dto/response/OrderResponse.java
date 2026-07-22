package com.order.projects.dto.response;

import com.order.projects.enums.OrderStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderResponse {

    Long id;

    BigDecimal totalPrice;

    OrderStatus status;

    @Builder.Default
    List<OrderItemResponse> items = new ArrayList<>();

    LocalDateTime createdAt;

    LocalDateTime updatedAt;
}
