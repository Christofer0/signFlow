package com.brillian.signflow.dto.response;

import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WorkflowTemplateSimpleResponse {

    private UUID id;
    private String name;
}
