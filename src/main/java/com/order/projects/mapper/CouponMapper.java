package com.order.projects.mapper;

import com.order.projects.dto.request.CouponCreateRequest;
import com.order.projects.dto.request.CouponUpdateRequest;
import com.order.projects.dto.response.CouponResponse;
import com.order.projects.entity.Coupon;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CouponMapper {

    Coupon toEntity(CouponCreateRequest request);

    CouponResponse toResponse(Coupon coupon);

    void update(CouponUpdateRequest request,
                @MappingTarget Coupon coupon);
}
