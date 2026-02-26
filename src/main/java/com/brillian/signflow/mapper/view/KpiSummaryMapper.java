package com.brillian.signflow.mapper.view;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.brillian.signflow.dto.response.view.KpiSummaryResponse;
import com.brillian.signflow.model.view.KpiSummaryView;


@Component
public class KpiSummaryMapper {
    public KpiSummaryResponse toResponse(KpiSummaryView view) {
        if (view == null) {
            return null;
        }
        return new KpiSummaryResponse(
            view.getLecturerName(),
            view.getLecturerNomorInduk(),
            view.getPositionName(),
            view.getPositionLevel(),
            view.getIsStructural(),
            view.getStudyProgram(),
                safeLong(view.getTotalRequests()),
                safeLong(view.getApproved()),
                safeLong(view.getRejected()),
                safeLong(view.getExpired()),
                safeBigDecimal(view.getAvgResponseMinutes()),
                safeBigDecimal(view.getApprovalRate())
        );

        
    }

    private Long safeLong(Long value) {
            return value != null ? value : 0L;
    }

    private BigDecimal safeBigDecimal(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
