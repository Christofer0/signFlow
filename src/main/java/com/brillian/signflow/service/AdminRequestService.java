package com.brillian.signflow.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.brillian.signflow.dto.response.admin.AdminStatisticResponse;
import com.brillian.signflow.dto.response.admin.LecturerPerformance;
import com.brillian.signflow.repo.AdminRequestRepository;
import com.brillian.signflow.security.UserPrincipal;

@Service
public class AdminRequestService {

    @Autowired
    private AdminRequestRepository adminRequestRepository;

    public AdminStatisticResponse getGlobalStatistics(UserPrincipal currentUser) {

        AdminStatisticResponse response = new AdminStatisticResponse();

        // 1. Total requests
        Long totalRequests = adminRequestRepository.count();
        response.setTotalRequests(totalRequests);

        // 2. Status counts
        List<Object[]> statusCountsRaw = adminRequestRepository.countByStatus();
        response.setStatusCounts(mapObjectListToMap(statusCountsRaw));

        // 3. Requests per month
        List<Object[]> perMonthRaw = adminRequestRepository.countByMonth();
        response.setRequestsPerMonth(mapObjectListToMap(perMonthRaw));

        // 4. Requests per faculty
        List<Object[]> perFacultyRaw = adminRequestRepository.countByFaculty();
        response.setRequestsPerFaculty(mapObjectListToMap(perFacultyRaw));

        // 5. Requests per type
        List<Object[]> perTypeRaw = adminRequestRepository.countByType();
        response.setRequestsPerType(mapObjectListToMap(perTypeRaw));

        // 6. Top fastest lecturers
        List<Object[]> fastestRaw = adminRequestRepository.topLecturersFastest();
        response.setTopFastestLecturers(mapLecturerPerformance(fastestRaw));

        // 7. Top slowest lecturers
        List<Object[]> slowestRaw = adminRequestRepository.topLecturersSlowest();
        response.setTopSlowestLecturers(mapLecturerPerformance(slowestRaw));

        // 8. Approval rate
        Long approved = response.getStatusCounts().getOrDefault("APPROVED", 0L);
        response.setApprovalRate(totalRequests > 0 ? (approved * 100.0 / totalRequests) : 0.0);

        return response;
    }

    // helper for mapping Object[] -> Map<String, Long>
    private Map<String, Long> mapObjectListToMap(List<Object[]> raw) {
        Map<String, Long> map = new HashMap<>();
        for (Object[] row : raw) {
            map.put(row[0].toString(), ((Number) row[1]).longValue());
        }
        return map;
    }

    // helper for mapping Object[] -> LecturerPerformance list
    private List<LecturerPerformance> mapLecturerPerformance(List<Object[]> raw) {
        List<LecturerPerformance> list = new ArrayList<>();
        for (Object[] row : raw) {
            LecturerPerformance lp = new LecturerPerformance();
            lp.setLecturerName(row[0].toString());
            lp.setAvgApprovalTimeHours(((Number) row[1]).doubleValue());
            list.add(lp);
        }
        return list;
    }
}

