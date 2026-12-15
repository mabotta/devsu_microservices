package com.devsu.customers.infrastructure.persistence.repository;

import com.devsu.customers.infrastructure.persistence.entity.OutboxEventEntity;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataOutboxRepository extends JpaRepository<OutboxEventEntity, UUID> {

    @Query(value = """
            SELECT *
            FROM customer_data.outbox_event
            WHERE status = 'PENDING' AND next_attempt_at <= :currentTime
            ORDER BY created_at
            LIMIT :batchSize
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<OutboxEventEntity> findReadyForDelivery(
            @Param("currentTime") Instant currentTime,
            @Param("batchSize") int batchSize);
}
