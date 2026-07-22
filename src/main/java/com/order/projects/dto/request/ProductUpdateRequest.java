package com.order.projects.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductUpdateRequest {

    @Size(max = 255, message = "Product name must not exceed 255 characters")
    String productName;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    String description;

    @DecimalMin(value = "0.00", inclusive = true, message = "Price must be a non-negative value")
    BigDecimal price;

    @Min(value = 0, message = "Stock must be a non-negative value")
    Integer stock;

}
