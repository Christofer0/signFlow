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
@Table(name = "lecturers")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Lecturer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User user;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 20)
    private String phone;

    @Column(length= 500, name = "signature_image_path")
    private String signatureImagePath;

    @CreationTimestamp
    @Column(name = "signature_updated_at")
    private LocalDateTime signatureUpdatedAt;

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
    @OneToMany(mappedBy = "lecturer", cascade = CascadeType.ALL)
    @Builder.Default
    private Set<LecturerStudyProgram> lecturerStudyPrograms = new HashSet<>();

    @OneToMany(mappedBy = "lecturer")
    @Builder.Default
    private Set<WorkflowLevelAssignment> workflowLevelAssignments = new HashSet<>();

    @OneToMany(mappedBy = "currentLecturer")
    @Builder.Default
    private Set<Request> currentRequests = new HashSet<>();

    @OneToMany(mappedBy = "lecturer")
    @Builder.Default
    private Set<RequestLog> requestLogs = new HashSet<>();

    @OneToMany(mappedBy = "lecturer", cascade = CascadeType.ALL)
    @Builder.Default
    private Set<Signature> signatures = new HashSet<>();

    @OneToMany(mappedBy = "lecturer", cascade = CascadeType.ALL)
    @Builder.Default
    private Set<KpiLecturer> kpiRecords = new HashSet<>();
}