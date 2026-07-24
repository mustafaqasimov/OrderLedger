package com.order.projects.dto.response;

import com.order.projects.enums.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description = "Status history response DTO")
public class StatusHistoryResponse {
    @Schema(description = "The ID of the status history entry")
    Long id;

    @Schema(description = "The ID of the order")
    Long orderId;

    @Schema(description = "The old status of the order")
    OrderStatus oldStatus;

    @Schema(description = "The new status of the order")
    OrderStatus newStatus;

    @Schema(description = "The date and time the status was updated")
    LocalDateTime createdAt;
}
