package com.brillian.signflow.model.view;
import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "vw_lecturer_dashboard")
@Getter
@NoArgsConstructor
public class LecturerDashboardView {
    @Id
    private UUID lecturerId;

    private String lecturerName;
    private String lecturerNomorInduk;

    private Long pendingCount;
    private Long approvedCount;
    private Long rejectedCount;
    private Long expiredCount;

    private Long urgentCount;

    private BigDecimal avgResponseTimeMinutes;

}