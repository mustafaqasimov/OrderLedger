package com.order.projects.dto.response;

import com.order.projects.enums.ActiveStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description = "Product response DTO")
public class ProductResponse {
    @Schema(description = "The ID of the product")
    Long id;

    @Schema(description = "The name of the product")
    String productName;

    @Schema(description = "The description of the product")
    String description;

    @Schema(description = "The price of the product")
    BigDecimal price;

    @Schema(description = "The stock quantity of the product")
    Integer stock;

    @Schema(description = "The active status of the product")
    ActiveStatus active;
}
