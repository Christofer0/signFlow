package com.brillian.signflow.model.view;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "vw_kpi_summary")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KpiSummaryView {

    @Id
    @Column(name = "lecturer_nomor_induk")
    private String lecturerNomorInduk;

    @Column(name = "lecturer_name")
    private String lecturerName;

    @Column(name = "position_name")
    private String positionName;

    @Column(name = "position_level")
    private Integer positionLevel;

    @Column(name = "is_structural")
    private Boolean isStructural;

    @Column(name = "study_program")
    private String studyProgram;

    @Column(name = "total_requests")
    private Long totalRequests;

    @Column(name = "approved")
    private Long approved;

    @Column(name = "rejected")
    private Long rejected;

    @Column(name = "expired")
    private Long expired;

    @Column(name = "avg_response_minutes")
    private BigDecimal avgResponseMinutes;

    @Column(name = "approval_rate")
    private BigDecimal approvalRate;
}

