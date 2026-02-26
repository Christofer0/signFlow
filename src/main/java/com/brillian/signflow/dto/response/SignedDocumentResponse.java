package com.brillian.signflow.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class SignedDocumentResponse {
    private UUID id;
    private UUID requestId;
    private String downloadUrl;
    private String verificationToken;
    private String verificationUrl;
    private LocalDateTime generatedAt;
}

