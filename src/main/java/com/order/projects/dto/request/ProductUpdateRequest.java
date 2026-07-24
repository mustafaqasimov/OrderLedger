package com.order.projects.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description = "Product update request DTO")
public class ProductUpdateRequest {

    @Schema(description = "The name of the product")
    @Size(max = 255, message = "Product name must not exceed 255 characters")
    String productName;

    @Schema(description = "The description of the product")
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    String description;

    @Schema(description = "The price of the product")
    @DecimalMin(value = "0.00", inclusive = true, message = "Price must be a non-negative value")
    BigDecimal price;

    @Schema(description = "The stock quantity of the product")
    @Min(value = 0, message = "Stock must be a non-negative value")
    Integer stock;

}
