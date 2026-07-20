package com.order.projects.entity;

import com.order.projects.entity.base.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Product extends BaseEntity {

    @Column(name = "product_name", nullable = false, length = 255)
    @Size(max = 255, message = "Product name must not exceed 255 characters")
    String productName;

    @Column(name = "description", length = 1000)
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    String description;

    @DecimalMin(value = "0.00", inclusive = true)
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    BigDecimal price;

    @Min(value = 0, message = "Stock must be non-negative")
    @Column(name = "stock", nullable = false)
    Integer stock;

    @Column(name = "rating")
    Double rating;
}
