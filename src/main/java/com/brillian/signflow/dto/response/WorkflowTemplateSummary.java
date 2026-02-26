package com.brillian.signflow.dto.response;

import java.util.UUID;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkflowTemplateSummary {

    private UUID id;
    private String code;
    private String name;
}

