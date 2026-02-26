package com.brillian.signflow.dto.response.requestResponse;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentInfo {
    private UUID id;
    private String title;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String mimeType;
}

