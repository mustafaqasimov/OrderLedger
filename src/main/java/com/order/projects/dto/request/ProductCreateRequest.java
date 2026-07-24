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
@Schema(description = "Product creation request DTO")
public class ProductCreateRequest {

    @Schema(description = "The name of the product")
    @NotBlank(message = "Product name is required")
    @Size(max = 255, message = "Product name must not exceed 255 characters")
    String productName;

    @Schema(description = "The description of the product")
    @NotBlank(message = "Description is required")
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    String description;

    @Schema(description = "The price of the product")
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.00", inclusive = true, message = "Price must be a non-negative value")
    BigDecimal price;

    @Schema(description = "The stock quantity of the product")
    @NotNull(message = "Stock is required")
    @Min(value = 0, message = "Stock must be a non-negative value")
    Integer stock;
}
