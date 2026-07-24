package com.order.projects.dto.response;

import com.order.projects.enums.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "Order response DTO")
public class OrderResponse {

    @Schema(description = "The ID of the order")
    Long id;

    @Schema(description = "The total price of the order")
    BigDecimal totalPrice;

    @Schema(description = "The status of the order")
    OrderStatus status;

    @Schema(description = "The items in the order")
    @Builder.Default
    List<OrderItemResponse> items = new ArrayList<>();

    @Schema(description = "The date and time the order was created")
    LocalDateTime createdAt;

    @Schema(description = "The date and time the order was last updated")
    LocalDateTime updatedAt;
}
