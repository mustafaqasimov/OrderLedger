package com.order.projects.dto.request;

import com.order.projects.enums.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description = "Order status update request DTO")
public class OrderStatusUpdateRequest {

    @Schema(description = "The new status for the order")
    @NotNull(message = "Status is required")
    OrderStatus newStatus;
}
