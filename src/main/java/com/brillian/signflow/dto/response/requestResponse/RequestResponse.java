package com.brillian.signflow.dto.response.requestResponse;

import java.time.LocalDateTime;
import java.util.UUID;

import com.brillian.signflow.model.enums.RequestStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequestResponse {
    
    private UUID id;

    private String requestNumber;

    private UUID studentId;

    private String studentName; // join
    
    private UUID requestTypeId;
    
    private UUID documentId;

    private Integer currentLevel;

    private UUID currentLecturerId;

    private String currentLecturerName; // join

    private RequestStatus status;

    private String rejectionReason;

    private LocalDateTime expiredAt;

    private LocalDateTime lastActionAt;
    
    private LocalDateTime completedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
