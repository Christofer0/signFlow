package com.brillian.signflow.model.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import com.brillian.signflow.model.enums.RequestStatus;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "requests")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Request {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "request_number", unique = true, nullable = false, length = 50)
    private String requestNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_type_id")
    private RequestType requestType;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "document_id", nullable = true)
    private Document document;

    @Column(name = "current_level", nullable = false)
    private Integer currentLevel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_lecturer_id")
    private Lecturer currentLecturer;

    // @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(columnDefinition = "request_status") 
    @Builder.Default
    private RequestStatus status = RequestStatus.PENDING;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name = "expired_at")
    private LocalDateTime expiredAt;

    @Column(name = "last_action_at")
    private LocalDateTime lastActionAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "scheduled_action", length = 50)
    private String scheduledAction; // "SCHEDULED_AUTO_APPROVE"
    
    @Column(name = "scheduled_at")
    private LocalDateTime scheduledAt;

    // Relationships
    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL)
    @Builder.Default
    private Set<RequestLog> requestLogs = new HashSet<>();

    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL)
    @Builder.Default
    private Set<Signature> signatures = new HashSet<>();

    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL)
    @Builder.Default
    private Set<Notification> notifications = new HashSet<>();
}