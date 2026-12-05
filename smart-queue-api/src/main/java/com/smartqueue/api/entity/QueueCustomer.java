package com.smartqueue.api.entity;

import com.smartqueue.api.enums.QueueStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "queue_customers")
@Getter
@Setter
@NoArgsConstructor
public class QueueCustomer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QueueStatus status;

    public QueueCustomer(String name) {
        this.name = name;
        this.createdAt = LocalDateTime.now();
        this.status = QueueStatus.WAITING;
    }
}