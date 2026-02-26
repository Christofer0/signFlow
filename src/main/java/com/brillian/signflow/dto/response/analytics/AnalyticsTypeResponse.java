package com.brillian.signflow.dto.response.analytics;

import java.util.List;

import lombok.Data;

@Data
public class AnalyticsTypeResponse {

    private List<String> labels;
    private List<Integer> values;

}

