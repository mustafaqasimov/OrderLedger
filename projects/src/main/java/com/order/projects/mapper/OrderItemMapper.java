package com.order.projects.mapper;

import com.order.projects.dto.response.OrderItemResponse;
import com.order.projects.entity.OrderItem;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {

    OrderItemResponse toResponse(OrderItem item);
}
