package com.order.projects.repository;

import com.order.projects.entity.Order;
import com.order.projects.entity.StatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {

    List<StatusHistory> findAllByOrder(Order order);
}
