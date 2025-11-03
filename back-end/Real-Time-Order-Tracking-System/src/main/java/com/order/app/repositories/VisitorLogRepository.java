package com.order.app.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.order.app.model.VisitorLog;

public interface VisitorLogRepository extends JpaRepository<VisitorLog, Long> {
    long countByAction(String action);
}
