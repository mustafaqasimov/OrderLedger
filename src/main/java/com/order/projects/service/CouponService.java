package com.order.projects.service;

import com.order.projects.dto.request.CouponCreateRequest;
import com.order.projects.dto.request.CouponUpdateRequest;
import com.order.projects.dto.response.CouponResponse;
import com.order.projects.entity.Coupon;
import com.order.projects.enums.ActiveStatus;
import com.order.projects.exception.error.ResourceAlreadyExistsException;
import com.order.projects.exception.error.ResourceNotFoundException;
import com.order.projects.mapper.CouponMapper;
import com.order.projects.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final CouponMapper couponMapper;

    @Transactional
    public CouponResponse createCoupon(CouponCreateRequest request) {

        if (couponRepository.existsByCode(request.getCode())) {
            throw new ResourceAlreadyExistsException("Coupon already exists");
        }

        Coupon coupon = couponMapper.toEntity(request);
        coupon.setActive(ActiveStatus.ACTIVE);
        coupon.setUsedCount(0);

        coupon = couponRepository.save(coupon);

        return couponMapper.toResponse(coupon);
    }

    public CouponResponse getCouponById(Long id) {

        Coupon coupon = couponRepository
                .findByIdAndActive(id, ActiveStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));

        return couponMapper.toResponse(coupon);
    }

    public Page<CouponResponse> getAllCoupons(Pageable pageable) {

        return couponRepository
                .findAllByActive(ActiveStatus.ACTIVE, pageable)
                .map(couponMapper::toResponse);
    }

    @Transactional
    public CouponResponse updateCoupon(Long id,
                                       CouponUpdateRequest request) {

        Coupon coupon = couponRepository
                .findByIdAndActive(id, ActiveStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));

        couponMapper.update(request, coupon);

        return couponMapper.toResponse(coupon);
    }

    @Transactional
    public void deleteCoupon(Long id) {

        Coupon coupon = couponRepository
                .findByIdAndActive(id, ActiveStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));

        coupon.setActive(ActiveStatus.INACTIVE);
    }
}
