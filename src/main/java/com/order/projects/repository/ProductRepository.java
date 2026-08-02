package com.order.projects.repository;

import com.order.projects.entity.Product;
import com.order.projects.enums.ActiveStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByIdAndActive(Long id, ActiveStatus active);

    Page<Product> findAllByActive(ActiveStatus active, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id = :id and p.active = :active")
    Optional<Product> findByIdAndActiveForUpdate(@Param("id") Long id, @Param("active") ActiveStatus active);
}
