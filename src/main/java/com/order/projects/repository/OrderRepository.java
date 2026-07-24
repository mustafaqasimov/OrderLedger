package com.order.projects.repository;

import com.order.projects.entity.Order;
import com.order.projects.entity.User;
import com.order.projects.enums.ActiveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByIdAndActiveAndUser(Long id, ActiveStatus active, User user);

    Page<Order> findAllByActiveAndUser(ActiveStatus active, User user, Pageable pageable);
}
