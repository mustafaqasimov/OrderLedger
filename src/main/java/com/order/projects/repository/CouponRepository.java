package com.order.projects.repository;

import com.order.projects.entity.Coupon;
import com.order.projects.enums.ActiveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {

    Optional<Coupon> findByCode(String code);

    Optional<Coupon> findByIdAndActive(Long id, ActiveStatus active);

    Page<Coupon> findAllByActive(ActiveStatus active, Pageable pageable);

    boolean existsByCode(String code);
}
