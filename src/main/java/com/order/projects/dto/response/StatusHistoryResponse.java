package com.order.projects.dto.response;

import com.order.projects.enums.OrderStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StatusHistoryResponse {
    Long id;

    Long orderId;

    OrderStatus oldStatus;

    OrderStatus newStatus;

    LocalDateTime createdAt;
}
