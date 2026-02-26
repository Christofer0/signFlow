package com.brillian.signflow.dto.response.requestResponse;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequestLogInfo {

    private Integer fromLevel;
    private Integer toLevel;

    private String action;          // dari LogAction
    private String lecturerName;    // dari Lecturer (opsional)

    private String note;
    private Integer responseDurationMinutes;

    private LocalDateTime actionTime;
}


