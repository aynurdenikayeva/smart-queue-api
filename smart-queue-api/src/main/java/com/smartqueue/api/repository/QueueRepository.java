package com.smartqueue.api.repository;


import com.smartqueue.api.entity.QueueCustomer;
import com.smartqueue.api.enums.QueueStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface QueueRepository
        extends JpaRepository<QueueCustomer,Long> {

    List<QueueCustomer> findByStatusOrderByCreatedAtAscIdAsc(
            QueueStatus status
    );
    @Query(value = """
            SELECT *
            FROM queue_customers
            WHERE status = 'WAITING'
            ORDER BY created_at ASC, id ASC
            LIMIT 1
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    Optional<QueueCustomer> findNextCustomerForUpdate();
    @Query("""
            SELECT COUNT(q)
            FROM QueueCustomer q
            WHERE q.status = :status
            AND (
                q.createdAt < :createdAt
                OR (
                    q.createdAt = :createdAt
                    AND q.id < :id
                )
            )
            """)
    long countCustomersBefore(
            @Param("status") QueueStatus status,
            @Param("createdAt") LocalDateTime createdAt,
            @Param("id") Long id
    );
}
