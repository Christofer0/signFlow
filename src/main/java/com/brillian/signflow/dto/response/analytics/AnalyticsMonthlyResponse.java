package com.brillian.signflow.dto.response.analytics;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AnalyticsMonthlyResponse {

    private int year;
    private List<String> labels;
    private List<Integer> values;


}

