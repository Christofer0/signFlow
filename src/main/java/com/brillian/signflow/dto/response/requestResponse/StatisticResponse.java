package com.brillian.signflow.dto.response.requestResponse;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class StatisticResponse {

    private Map<String, Long> summary;

    private List<RequestResponse> recentRequests;

    private Double avgApprovalDays;
}

