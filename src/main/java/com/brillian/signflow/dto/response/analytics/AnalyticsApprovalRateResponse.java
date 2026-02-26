package com.brillian.signflow.dto.response.analytics;

import java.util.List;

import lombok.Data;

@Data
public class AnalyticsApprovalRateResponse {

    private int year;
    private List<String> labels;
    private List<Double> values;

    
}
