package com.brillian.signflow.dto.request.update;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateWorkflowTemplateRequest {

    @Size(max = 100)
    private String name;

    @Size(max = 500)
    private String description;

    @Min(1)
    private Integer startLevel;

    @Min(1)
    private Integer minLevel;

    @Min(1)
    private Integer expiredDaysPerLevel;

    private Boolean autoEscalate;

    @Min(1)
    private Integer notifyBeforeExpiredHours;
}

