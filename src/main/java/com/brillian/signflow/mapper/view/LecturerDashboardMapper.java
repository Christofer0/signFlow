package com.brillian.signflow.mapper.view;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.brillian.signflow.dto.response.view.LecturerDashboardResponse;
import com.brillian.signflow.model.view.LecturerDashboardView;

@Component 
public class LecturerDashboardMapper {

    // Hapus kata 'static'
    public LecturerDashboardResponse toResponse(LecturerDashboardView view) {
        if (view == null) {
            return null;
        }
        return new LecturerDashboardResponse(
                view.getLecturerId(),
                view.getLecturerName(),
                view.getLecturerNomorInduk(),
                safeLong(view.getPendingCount()),
                safeLong(view.getApprovedCount()),
                safeLong(view.getRejectedCount()),
                safeLong(view.getExpiredCount()),
                safeLong(view.getUrgentCount()),
                safeBigDecimal(view.getAvgResponseTimeMinutes())
        );
    }

    private Long safeLong(Long value) {
        return value != null ? value : 0L;
    }

    private BigDecimal safeBigDecimal(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}