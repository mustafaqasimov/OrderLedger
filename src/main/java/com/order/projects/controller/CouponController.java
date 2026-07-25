package com.order.projects.controller;

import com.order.projects.dto.request.CouponCreateRequest;
import com.order.projects.dto.request.CouponUpdateRequest;
import com.order.projects.dto.response.CouponResponse;
import com.order.projects.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/coupons")
@RequiredArgsConstructor
@Tag(name = "Coupons", description = "Coupon Management APIs")
public class CouponController {

    private final CouponService couponService;

    @Operation(summary = "Create a new coupon")
    @PostMapping
    public ResponseEntity<CouponResponse> createCoupon(
            @RequestBody @Valid CouponCreateRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(couponService.createCoupon(request));
    }

    @Operation(summary = "Get coupon by ID")
    @GetMapping("/{id}")
    public ResponseEntity<CouponResponse> getCouponById(@PathVariable Long id) {
        return ResponseEntity.ok(couponService.getCouponById(id));
    }

    @Operation(summary = "Get all coupons")
    @GetMapping
    public ResponseEntity<Page<CouponResponse>> getAllCoupons(
            @PageableDefault(size = 10, sort = "createdAt",
                    direction = Sort.Direction.DESC)
            Pageable pageable) {

        return ResponseEntity.ok(couponService.getAllCoupons(pageable));
    }

    @Operation(summary = "Update a coupon")
    @PutMapping("/{id}")
    public ResponseEntity<CouponResponse> updateCoupon(
            @PathVariable Long id,
            @RequestBody @Valid CouponUpdateRequest request) {

        return ResponseEntity.ok(couponService.updateCoupon(id, request));
    }

    @Operation(summary = "Delete a coupon")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCoupon(@PathVariable Long id) {
        couponService.deleteCoupon(id);
        return ResponseEntity.noContent().build();
    }
}
