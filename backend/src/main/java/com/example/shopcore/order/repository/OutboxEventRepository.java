package com.example.shopcore.order.repository;

import java.util.List;
import java.util.UUID;

import com.example.shopcore.order.entity.OutboxEvent;
import com.example.shopcore.order.enums.OutboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {
    //need to limit 10
    List<OutboxEvent> findTop10ByStatusOrderByCreatedAtAscIdAsc(OutboxStatus status);
}
