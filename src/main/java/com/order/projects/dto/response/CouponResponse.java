package com.order.projects.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@Schema(description = "Coupon response DTO")
public class CouponResponse {

    @Schema(description = "The unique ID for the coupon")
    Long id;

    @Schema(description = "The unique code for the coupon")
    String code;

    @Schema(description = "The discount amount for the coupon")
    BigDecimal discountAmount;

    @Schema(description = "The expiration date for the coupon")
    LocalDateTime expiresAt;

    @Schema(description = "The maximum number of times the coupon can be used")
    Integer maxUsage;

    @Schema(description = "The number of times the coupon has been used")
    Integer usedCount;
}
