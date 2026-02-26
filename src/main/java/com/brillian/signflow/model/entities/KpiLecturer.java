package com.brillian.signflow.model.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "kpi_lecturer",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"lecturer_id", "period_start", "period_end"}
    )
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KpiLecturer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lecturer_id", nullable = false)
    private Lecturer lecturer;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Column(name = "total_requests")
    @Builder.Default
    private Integer totalRequests = 0;

    @Column(name = "total_approved")
    @Builder.Default
    private Integer totalApproved = 0;

    @Column(name = "total_rejected")
    @Builder.Default
    private Integer totalRejected = 0;

    @Column(name = "total_expired")
    @Builder.Default
    private Integer totalExpired = 0;

    @Column(name = "total_escalated")
    @Builder.Default
    private Integer totalEscalated = 0;

    @Column(name = "avg_response_time_minutes", precision = 10, scale = 2)
    private BigDecimal avgResponseTimeMinutes;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}