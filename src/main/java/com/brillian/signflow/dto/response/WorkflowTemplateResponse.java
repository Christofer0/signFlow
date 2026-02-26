package com.brillian.signflow.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowTemplateResponse {

    private UUID id;

    private String code;
    private String name;
    private String description;

    private Integer startLevel;
    private Integer minLevel;
    private Integer expiredDaysPerLevel;

    private Boolean autoEscalate;
    private Integer notifyBeforeExpiredHours;

    private Boolean isActive;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
