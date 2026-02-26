package com.brillian.signflow.dto.response.analytics;

import java.util.List;

import lombok.Data;

@Data
public class AnalyticsDailyResponse {

    private int year;
    private int month;
    private List<String> labels;
    private List<Integer> values;

}

