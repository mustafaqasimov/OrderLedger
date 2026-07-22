package com.order.projects.entity;

import com.order.projects.entity.base.BaseEntity;
import com.order.projects.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "status_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@ToString(callSuper = true)
public class StatusHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    @ToString.Exclude
    Order order;

    @Column(name = "old_status",nullable = false)
    @Enumerated(EnumType.STRING)
    OrderStatus oldStatus;

    @Column(name = "new_status",nullable = false)
    @Enumerated(EnumType.STRING)
    OrderStatus newStatus;
}
