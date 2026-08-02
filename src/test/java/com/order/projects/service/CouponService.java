package com.order.projects.service;

import com.order.projects.dto.request.CouponCreateRequest;
import com.order.projects.dto.response.CouponResponse;
import com.order.projects.entity.Coupon;
import com.order.projects.enums.ActiveStatus;
import com.order.projects.exception.error.ResourceAlreadyExistsException;
import com.order.projects.exception.error.ResourceNotFoundException;
import com.order.projects.mapper.CouponMapper;
import com.order.projects.repository.CouponRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CouponServiceTest {

    @Mock
    private CouponRepository couponRepository;
    @Mock
    private CouponMapper couponMapper;

    @InjectMocks
    private CouponService couponService;

    private Coupon coupon(Long id, String code, int usedCount, int maxUsage, LocalDateTime expiresAt) {
        Coupon coupon = Coupon.builder()
                .code(code)
                .discountAmount(new BigDecimal("10.00"))
                .expiresAt(expiresAt)
                .maxUsage(maxUsage)
                .usedCount(usedCount)
                .build();
        coupon.setId(id);
        coupon.setActive(ActiveStatus.ACTIVE);
        return coupon;
    }

    @Test
    void createCoupon_withNewCode_savesActiveCouponWithZeroUsage() {
        CouponCreateRequest request = new CouponCreateRequest(
                "WELCOME10", new BigDecimal("10.00"), LocalDateTime.now().plusDays(30), 100
        );

        when(couponRepository.existsByCode("WELCOME10")).thenReturn(false);
        Coupon mappedEntity = Coupon.builder()
                .code("WELCOME10")
                .discountAmount(request.getDiscountAmount())
                .expiresAt(request.getExpiresAt())
                .maxUsage(request.getMaxUsage())
                .build();
        when(couponMapper.toEntity(request)).thenReturn(mappedEntity);
        when(couponRepository.save(any(Coupon.class))).thenAnswer(inv -> inv.getArgument(0));
        when(couponMapper.toResponse(any(Coupon.class))).thenReturn(new CouponResponse());

        couponService.createCoupon(request);

        // must be forced to ACTIVE + usedCount 0 regardless of what the mapper produced,
        // since these are server-owned invariants, not client input
        verify(couponRepository).save(argThat(c ->
                c.getActive() == ActiveStatus.ACTIVE && c.getUsedCount() == 0
        ));
    }

    @Test
    void createCoupon_withExistingCode_isRejectedBeforeTouchingMapperOrSave() {
        CouponCreateRequest request = new CouponCreateRequest(
                "WELCOME10", new BigDecimal("10.00"), LocalDateTime.now().plusDays(30), 100
        );
        when(couponRepository.existsByCode("WELCOME10")).thenReturn(true);

        assertThatThrownBy(() -> couponService.createCoupon(request))
                .isInstanceOf(ResourceAlreadyExistsException.class);

        verifyNoInteractions(couponMapper);
        verify(couponRepository, never()).save(any());
    }

    @Test
    void getCouponById_activeCoupon_returnsResponse() {
        Coupon coupon = coupon(1L, "WELCOME10", 0, 100, LocalDateTime.now().plusDays(30));
        when(couponRepository.findByIdAndActive(1L, ActiveStatus.ACTIVE)).thenReturn(Optional.of(coupon));
        when(couponMapper.toResponse(coupon)).thenReturn(new CouponResponse());

        assertThat(couponService.getCouponById(1L)).isNotNull();
    }

    @Test
    void getCouponById_missingOrInactive_throwsResourceNotFoundException() {
        when(couponRepository.findByIdAndActive(1L, ActiveStatus.ACTIVE)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> couponService.getCouponById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateCoupon_appliesMapperChangesToManagedEntity() {
        Coupon coupon = coupon(1L, "OLDCODE", 0, 100, LocalDateTime.now().plusDays(30));
        when(couponRepository.findByIdAndActive(1L, ActiveStatus.ACTIVE)).thenReturn(Optional.of(coupon));
        when(couponMapper.toResponse(coupon)).thenReturn(new CouponResponse());

        var request = new com.order.projects.dto.request.CouponUpdateRequest(
                "NEWCODE", new BigDecimal("15.00"), LocalDateTime.now().plusDays(60), 50
        );

        couponService.updateCoupon(1L, request);

        // update() mutates the managed entity in place — relies on JPA dirty
        // checking to persist, so no explicit save() call is expected here
        verify(couponMapper).update(request, coupon);
        verify(couponRepository, never()).save(any());
    }

    @Test
    void updateCoupon_missingOrInactive_throwsResourceNotFoundException() {
        when(couponRepository.findByIdAndActive(1L, ActiveStatus.ACTIVE)).thenReturn(Optional.empty());

        var request = new com.order.projects.dto.request.CouponUpdateRequest(
                "NEWCODE", new BigDecimal("15.00"), LocalDateTime.now().plusDays(60), 50
        );

        assertThatThrownBy(() -> couponService.updateCoupon(1L, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteCoupon_marksInactiveWithoutHardDeleting() {
        Coupon coupon = coupon(1L, "WELCOME10", 0, 100, LocalDateTime.now().plusDays(30));
        when(couponRepository.findByIdAndActive(1L, ActiveStatus.ACTIVE)).thenReturn(Optional.of(coupon));

        couponService.deleteCoupon(1L);

        assertThat(coupon.getActive()).isEqualTo(ActiveStatus.INACTIVE);
        verify(couponRepository, never()).delete(any());
        verify(couponRepository, never()).deleteById(any());
    }

    @Test
    void deleteCoupon_alreadyInactiveOrMissing_throwsResourceNotFoundException() {
        when(couponRepository.findByIdAndActive(1L, ActiveStatus.ACTIVE)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> couponService.deleteCoupon(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
