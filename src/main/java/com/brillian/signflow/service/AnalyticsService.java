package com.brillian.signflow.service;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.brillian.signflow.dto.response.analytics.AnalyticsApprovalRateResponse;
import com.brillian.signflow.dto.response.analytics.AnalyticsAvgProcessingTimeResponse;
import com.brillian.signflow.dto.response.analytics.AnalyticsDailyResponse;
import com.brillian.signflow.dto.response.analytics.AnalyticsMonthlyResponse;
import com.brillian.signflow.dto.response.analytics.AnalyticsTypeResponse;
import com.brillian.signflow.repo.RequestRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsService {
    
    private final RequestRepository requestRepository;

    /**
     * Generate KPI for specific lecturer and period
     */
    @Transactional
    public AnalyticsMonthlyResponse getMonthlyRequests(Integer years) {
        int currentYear = Year.now().getValue();

        if (years == null) {
            throw new RuntimeException("Year is required");
        }

        if (years < currentYear - 5) {
            throw new ResponseStatusException(HttpStatus.GONE, "Data is expired (older than 5 years)");
        }

        LocalDateTime startDate = LocalDateTime.of(years, 1, 1, 0, 0);
        LocalDateTime endDate = startDate.plusYears(1);
        // 🔹 ambil data dari DB
        List<Object[]> results = requestRepository.countRequestsPerMonth(startDate, endDate);

        // 🔹 siapkan 12 bulan default = 0
        List<String> labels = List.of(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        );

        List<Integer> values = new ArrayList<>(Collections.nCopies(12, 0));

        // 🔹 mapping hasil query ke array
        for (Object[] row : results) {
            int month = (int) row[0];   // 1–12
            long total = (long) row[1];

            values.set(month - 1, (int) total);
        }

        // 🔹 build response
        AnalyticsMonthlyResponse response = new AnalyticsMonthlyResponse();
        response.setYear(years);
        response.setLabels(labels);
        response.setValues(values);

        return response;
    }

    @Transactional
    public AnalyticsDailyResponse getDailyRequests(Integer year, Integer month) {

        int currentYear = Year.now().getValue();

        // 🔹 Validasi
        if (year == null || month == null) {
            throw new RuntimeException("Year and month are required");
        }

        if (month < 1 || month > 12) {
            throw new RuntimeException("Invalid month");
        }

        if (year < currentYear - 5) {
            throw new ResponseStatusException(HttpStatus.GONE, "Data is expired");
        }

        // 🔹 Range tanggal (IMPORTANT)
        LocalDateTime startDate = LocalDateTime.of(year, month, 1, 0, 0);
        LocalDateTime endDate = startDate.plusMonths(1);

        // 🔹 Query DB
        List<Object[]> results = requestRepository.countRequestsPerDay(startDate, endDate);

        // 🔹 Hitung jumlah hari dalam bulan
        int daysInMonth = startDate.toLocalDate().lengthOfMonth();

        // 🔹 Labels & default values
        List<String> labels = new ArrayList<>();
        List<Integer> values = new ArrayList<>(Collections.nCopies(daysInMonth, 0));

        for (int i = 1; i <= daysInMonth; i++) {
            labels.add(String.valueOf(i));
        }

        // 🔹 Mapping hasil query
        for (Object[] row : results) {
            int day = (int) row[0];     // 1–31
            long total = (long) row[1];

            values.set(day - 1, (int) total);
        }

        // 🔹 Build response
        AnalyticsDailyResponse response = new AnalyticsDailyResponse();
        response.setYear(year);
        response.setMonth(month);
        response.setLabels(labels);
        response.setValues(values);

        return response;
    }

    @Transactional
    public AnalyticsTypeResponse getRequestsByType() {

        List<Object[]> results = requestRepository.countRequestsByType();

        List<String> labels = new ArrayList<>();
        List<Integer> values = new ArrayList<>();

        for (Object[] row : results) {
            String type = (String) row[0];
            long total = (long) row[1];

            labels.add(type);
            values.add((int) total);
        }

        AnalyticsTypeResponse response = new AnalyticsTypeResponse();
        response.setLabels(labels);
        response.setValues(values);

        return response;
    }

    @Transactional
    public AnalyticsApprovalRateResponse getApprovalRate(Integer year) {

        int currentYear = Year.now().getValue();

        // 🔹 Validasi
        if (year == null) {
            throw new RuntimeException("Year is required");
        }

        if (year < currentYear - 5) {
            throw new ResponseStatusException(HttpStatus.GONE, "Data is expired");
        }

        // 🔹 Date range
        LocalDateTime startDate = LocalDateTime.of(year, 1, 1, 0, 0);
        LocalDateTime endDate = startDate.plusYears(1);

        // 🔹 Query
        List<Object[]> results = requestRepository.getApprovalRatePerMonth(startDate, endDate);

        // 🔹 Labels & default values
        List<String> labels = List.of(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        );

        List<Double> values = new ArrayList<>(Collections.nCopies(12, 0.0));

        // 🔹 Mapping
        for (Object[] row : results) {
            int month = (int) row[0];
            long total = (long) row[1];
            long approved = row[2] != null ? (long) row[2] : 0;

            double rate = 0.0;

            if (total > 0) {
                rate = (approved * 100.0) / total;
            }

            values.set(month - 1, rate);
        }

        // 🔹 Build response
        AnalyticsApprovalRateResponse response = new AnalyticsApprovalRateResponse();
        response.setYear(year);
        response.setLabels(labels);
        response.setValues(values);

        return response;
    }


    @Transactional
    public AnalyticsAvgProcessingTimeResponse getAvgProcessingTime(Integer year) {

        int currentYear = Year.now().getValue();

        // 🔹 Validasi
        if (year == null) {
            throw new RuntimeException("Year is required");
        }

        if (year < currentYear - 5) {
            throw new ResponseStatusException(HttpStatus.GONE, "Data is expired");
        }

        // 🔹 Date range
        LocalDateTime startDate = LocalDateTime.of(year, 1, 1, 0, 0);
        LocalDateTime endDate = startDate.plusYears(1);

        // 🔹 Query
        List<Object[]> results = requestRepository.getAvgProcessingTimePerMonth(startDate, endDate);

        // 🔹 Labels & default values
        List<String> labels = List.of(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        );

        List<Double> values = new ArrayList<>(Collections.nCopies(12, 0.0));

        // 🔹 Mapping
        for (Object[] row : results) {
            int month = ((Number) row[0]).intValue();
            double avgHours = row[1] != null ? ((Number) row[1]).doubleValue() : 0.0;

            values.set(month - 1, avgHours);
        }

        // 🔹 Build response
        AnalyticsAvgProcessingTimeResponse response = new AnalyticsAvgProcessingTimeResponse();
        response.setYear(year);
        response.setLabels(labels);
        response.setValues(values);

        return response;
    }



}

// getMonthlyRequests
// getRequestsByType()
// getApprovalRate()
// getAvgProcessingTime()