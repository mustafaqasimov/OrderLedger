package com.order.projects.entity;

import com.order.projects.entity.base.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "coupons")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@ToString(callSuper = true)
public class Coupon extends BaseEntity {

    @Column(nullable = false, unique = true, length = 50)
    String code;

    @Column(nullable = false, precision = 10, scale = 2)
    BigDecimal discountAmount;

    @Column(nullable = false)
    LocalDateTime expiresAt;

    @Column(nullable = false)
    Integer maxUsage;

    @Builder.Default
    @Column(nullable = false)
    Integer usedCount = 0;
}
