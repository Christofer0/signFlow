package com.brillian.signflow.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DocumentResponse {

    private UUID id;

    private String title;

    private String fileName;     // nama file yang bisa ditampilkan

    private Long fileSize;

    private String mimeType;

    private Integer version;

    private LocalDateTime createdAt;
}
