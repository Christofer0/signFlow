package com.brillian.signflow.dto.response.admin;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class AdminStatisticResponse {
    private Long totalRequests;
    private Map<String, Long> statusCounts; // Pending, Approved, Rejected, Expired, InProgress
    private Map<String, Long> requestsPerMonth; // Jan=40, Feb=50
    private Map<String, Long> requestsPerFaculty;
    private Map<String, Long> requestsPerType; // jenis surat
    private List<LecturerPerformance> topFastestLecturers;
    private List<LecturerPerformance> topSlowestLecturers;
    private Double approvalRate; // 0-100 %
}
