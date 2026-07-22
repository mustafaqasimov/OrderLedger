package com.order.projects.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderItemResponse {

    Long id;

    Long productId;

    String productName;

    Integer quantity;

    BigDecimal unitPrice;

    BigDecimal lineTotal;
}
