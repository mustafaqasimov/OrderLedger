package com.order.projects.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description = "Order creation request DTO")
public class OrderCreateRequest {

    @Schema(description = "List of items in the order")
    @Valid
    @NotEmpty(message = "Order must contain at least one item")
    List<OrderItemRequest> items;

    @Schema(description = "Code of the coupon to be applied")
    String couponCode;
}
