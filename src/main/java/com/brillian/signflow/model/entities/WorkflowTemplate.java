package com.brillian.signflow.model.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "workflow_templates")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false, length = 20)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "start_level")
    @Builder.Default
    private Integer startLevel = 3;

    @Column(name = "min_level")
    @Builder.Default
    private Integer minLevel = 1;

    @Column(name = "expired_days_per_level")
    @Builder.Default
    private Integer expiredDaysPerLevel = 3;

    @Column(name = "auto_escalate")
    @Builder.Default
    private Boolean autoEscalate = true;

    @Column(name = "notify_before_expired_hours")
    @Builder.Default
    private Integer notifyBeforeExpiredHours = 24;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relationships
    @OneToMany(mappedBy = "workflowTemplate", cascade = CascadeType.ALL)
    @Builder.Default
    private Set<WorkflowLevelAssignment> workflowLevelAssignments = new HashSet<>();

    @OneToMany(mappedBy = "workflowTemplate")
    @Builder.Default
    private Set<RequestType> requestTypes = new HashSet<>();
}