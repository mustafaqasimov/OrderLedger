package com.order.projects.mapper;

import com.order.projects.dto.response.OrderResponse;
import com.order.projects.entity.Order;
import org.mapstruct.Mapper;

@Mapper(
        componentModel = "spring",
        uses = {OrderItemMapper.class}
)
public interface OrderMapper {

    OrderResponse toResponse(Order order);

}
