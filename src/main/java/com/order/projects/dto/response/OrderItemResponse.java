package com.order.projects.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description = "Order item response DTO")
public class OrderItemResponse {

    @Schema(description = "The ID of the order item")
    Long id;

    @Schema(description = "The ID of the product")
    Long productId;

    @Schema(description = "The name of the product")
    String productName;

    @Schema(description = "The quantity of the product")
    Integer quantity;

    @Schema(description = "The unit price of the product")
    BigDecimal unitPrice;

    @Schema(description = "The total price of the order item")
    BigDecimal lineTotal;
}
