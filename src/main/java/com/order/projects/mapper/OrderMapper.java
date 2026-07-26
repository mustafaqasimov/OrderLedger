package com.order.projects.mapper;

import com.order.projects.dto.request.OrderCreateRequest;
import com.order.projects.dto.response.OrderResponse;
import com.order.projects.entity.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {OrderItemMapper.class}
)
public interface OrderMapper {

    Order toEntity(OrderCreateRequest request);

    @Mapping(source = "orderItems", target = "items")
    OrderResponse toResponse(Order order);

}
