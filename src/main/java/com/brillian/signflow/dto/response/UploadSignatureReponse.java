package com.brillian.signflow.dto.response;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UploadSignatureReponse {

    private String signatureImageUrl;
    private LocalDateTime updatedAt;

}