package com.brillian.signflow.dto.request.create;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class CreateWorkflowTemplateRequest {

    @NotBlank
    @Size(max = 20)
    private String code;

    @NotBlank
    @Size(max = 100)
    private String name;

    @Size(max = 500)
    private String description;

    @NotNull
    @Min(1)
    private Integer startLevel;

    @NotNull
    @Min(1)
    private Integer minLevel;

    @NotNull
    @Min(1)
    private Integer expiredDaysPerLevel;

    @NotNull
    private Boolean autoEscalate;

    @NotNull
    @Min(1)
    private Integer notifyBeforeExpiredHours;
}

