package com.example.shopcore.order.repository;

import java.util.UUID;

import com.example.shopcore.order.entity.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {
}
