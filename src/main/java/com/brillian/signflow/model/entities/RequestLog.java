package com.brillian.signflow.model.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.brillian.signflow.model.enums.LogAction;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "request_logs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequestLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", nullable = false)
    private Request request;

    @Column(name = "from_level")
    private Integer fromLevel;

    @Column(name = "to_level")
    private Integer toLevel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lecturer_id")
    private Lecturer lecturer;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false, name = "action")
    private LogAction action;

    @Column(columnDefinition = "TEXT")
    private String note;

    @Column(name = "response_duration_minutes")
    private Integer responseDurationMinutes;

    @CreationTimestamp
    @Column(name = "action_time", updatable = false)
    private LocalDateTime actionTime;
}
