package com.brillian.signflow.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import com.brillian.signflow.model.enums.NotificationType;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotificationResponse {
    
    private UUID id;
    private String title;
    private String message;
    private NotificationType type;
    private Boolean isRead;
    private LocalDateTime readAt;
    
    // Request info
    private UUID requestId;
    private String requestNumber;
    
    private LocalDateTime createdAt;
}