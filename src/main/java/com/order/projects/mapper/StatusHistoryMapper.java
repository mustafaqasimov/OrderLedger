package com.order.projects.mapper;

import com.order.projects.dto.response.StatusHistoryResponse;
import com.order.projects.entity.StatusHistory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StatusHistoryMapper {

    @Mapping(source = "order.id", target = "orderId")
    StatusHistoryResponse toResponse(StatusHistory statusHistory);
}
