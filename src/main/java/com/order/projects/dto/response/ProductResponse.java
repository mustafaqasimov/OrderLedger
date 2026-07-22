package com.order.projects.dto.response;

import com.order.projects.enums.ActiveStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductResponse {
    Long id;
    String productName;
    String description;
    BigDecimal price;
    Integer stock;
    ActiveStatus active;
}
