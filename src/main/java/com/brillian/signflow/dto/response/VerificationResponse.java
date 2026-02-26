package com.brillian.signflow.dto.response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder
public class VerificationResponse {
    private boolean valid;
    private String message;
    private UUID requestId;
    private String studentName;
    private String requestType;
    private LocalDateTime approvedAt;
    private List<SignerInfo> signers;

    @Data @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SignerInfo {
        private String lecturerName;
        private Integer level;
        private LocalDateTime signedAt;
    }
}
