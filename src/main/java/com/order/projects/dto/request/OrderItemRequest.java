package com.order.projects.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description = "Order item request DTO")
public class OrderItemRequest {

    @Schema(description = "The ID of the product")
    @NotNull(message = "Product ID is required")
    Long productId;

    @Schema(description = "The quantity of the product")
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Minimum quantity is 1")
    Integer quantity;
}
