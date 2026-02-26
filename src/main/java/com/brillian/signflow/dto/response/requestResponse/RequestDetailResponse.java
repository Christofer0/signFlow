package com.brillian.signflow.dto.response.requestResponse;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequestDetailResponse {

    // ===== Request utama =====
    private UUID id;
    private String requestNumber;
    private String status;
    private Integer currentLevel;
    private LocalDateTime expiredAt;
    private LocalDateTime createdAt;
    private LocalDateTime lastActionAt;

    // ===== Request Type =====
    private RequestTypeInfo requestType;

    // ===== Mahasiswa =====
    private StudentInfo student;

    // ===== Dokumen (opsional) =====
    private DocumentInfo document;

    // ===== Approver saat ini =====
    private LecturerInfo currentLecturer;

    // ===== Riwayat / Log =====
    private List<RequestLogInfo> logs;
}
