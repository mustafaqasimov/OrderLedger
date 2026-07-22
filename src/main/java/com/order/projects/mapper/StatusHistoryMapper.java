package com.order.projects.mapper;

import com.order.projects.dto.response.StatusHistoryResponse;
import com.order.projects.entity.StatusHistory;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface StatusHistoryMapper {

    StatusHistoryResponse toResponse(StatusHistory history);
}
