package com.order.projects.mapper;

import com.order.projects.dto.request.RegisterRequest;
import com.order.projects.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    User toEntity(RegisterRequest request);

}
