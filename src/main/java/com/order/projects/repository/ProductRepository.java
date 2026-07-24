package com.order.projects.repository;

import com.order.projects.entity.Product;
import com.order.projects.enums.ActiveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByIdAndActive(Long id, ActiveStatus active);

    Page<Product> findAllByActive(ActiveStatus active, Pageable pageable);
}
