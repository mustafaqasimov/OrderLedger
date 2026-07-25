package com.order.projects.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description = "Coupon creation request DTO")
public class CouponCreateRequest {

    @Schema(description = "The unique code for the coupon")
    @NotBlank(message = "Coupon code is required")
    String code;

    @Schema(description = "The discount amount for the coupon")
    @Positive(message = "Discount amount must be a positive value")
    BigDecimal discountAmount;

    @Schema(description = "The expiration date for the coupon")
    @Future(message = "Expiration date must be in the future")
    @NotNull(message = "Expiration date is required")
    private LocalDateTime expiresAt;

    @Schema(description = "The maximum number of times the coupon can be used")
    @Positive(message = "Maximum usage must be a positive value")
    private Integer maxUsage;
}
