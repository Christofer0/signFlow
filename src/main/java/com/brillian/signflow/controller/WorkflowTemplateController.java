package com.brillian.signflow.controller;


import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.brillian.signflow.dto.request.create.CreateWorkflowAssignmentRequest;
import com.brillian.signflow.dto.request.create.CreateWorkflowTemplateRequest;
import com.brillian.signflow.dto.request.update.UpdateWorkflowTemplateRequest;
import com.brillian.signflow.dto.response.ApiResponse;
import com.brillian.signflow.dto.response.WorkflowAssignmentResponse;
import com.brillian.signflow.dto.response.WorkflowTemplateResponse;
import com.brillian.signflow.service.WorkFlowTemplateService;
import com.brillian.signflow.service.WorkflowAssignmentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/workflow-templates")
@RequiredArgsConstructor
public class WorkflowTemplateController {
    
    private final WorkFlowTemplateService workflowTemplateService;
    private final WorkflowAssignmentService workflowAssignmentService;

    /**
        * create new workflow-templates
        * POST   /api/workflow-templates
    **/
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<WorkflowTemplateResponse>> createWorkflowTemplate(
        @Valid @RequestBody CreateWorkflowTemplateRequest request) {
        
        log.info("POST /api/workflow-template - create WorkflowTemplate {}", request.getName());            

        WorkflowTemplateResponse response = workflowTemplateService.createWorkflowTemplate(request);

        return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(ApiResponse.success("WorkFlow Template created succesfully", response));
    }

    /**
        * get all workFlow Template
        * GET /api/workflow-templates/
    **/
   @GetMapping
   public ResponseEntity<ApiResponse<List<WorkflowTemplateResponse>>> getAllWorkflowTemplate(){
        return ResponseEntity.ok(
            ApiResponse.success(
                "workflow templates retrived",
                workflowTemplateService.getAllWorkflowTemplate()
            )
        );
   }

   /**
        * get all workFlow Template
        * GET    /api/workflow-templates/{id}
    **/
   @GetMapping("/{workflowTemplateId}")
   public ResponseEntity<ApiResponse<WorkflowTemplateResponse>> getWorkflowTemplateById(
    @PathVariable UUID workflowTemplateId) {
        log.info("GET    /api/workflow-templates/ {}",workflowTemplateId);
        
        WorkflowTemplateResponse response = workflowTemplateService.getWorkflowTemplateById(workflowTemplateId);

        return ResponseEntity.ok(ApiResponse.success("workflow template",response));
    }

    /**
        * update WorkFlow Template
        * PUT    /api/workflow-templates/{id}
    **/
    @PutMapping("/{workflowTemplateId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Object>> updateWorkFlowTemplate(
        @PathVariable UUID workflowTemplateId,
        @Valid @RequestBody UpdateWorkflowTemplateRequest request) {
            log.info("PUT    /api/workflow-templates/{}",workflowTemplateId);

            WorkflowTemplateResponse response = workflowTemplateService.updateWorkflowTemplate(workflowTemplateId, request);

            return ResponseEntity.ok(ApiResponse.success("Workflow Template", response));
        }
    
    /**
        * update WorkFlow Template
        * DELETE /api/workflow-templates/{id}
    **/
    @DeleteMapping("/{workflowTemplateId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> softDeleteWorkflowTemplate(
        @PathVariable UUID workflowTemplateId) {

            log.info("DELETE /api/workflow-templates/{id}", workflowTemplateId);

            workflowTemplateService.softDeleteWorkflowDTemplate(workflowTemplateId);

            return ResponseEntity.ok(ApiResponse.success("Workflow Template",null));
        }

    /**
        * update WorkFlow Template
        * POST /api/workflow-templates/{id}/assignments
    **/
    @PostMapping("/{workflowTemplateId}/assignments")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<WorkflowAssignmentResponse>> createWorkflowAssignment(
        @PathVariable UUID workflowTemplateId,
        @Valid @RequestBody CreateWorkflowAssignmentRequest request) {
            log.info("POST /api/workflow-templates/{id}/assignments", workflowTemplateId);

            WorkflowAssignmentResponse response = workflowAssignmentService.createWorkflowAssignment(workflowTemplateId, request);

            return ResponseEntity.status(HttpStatus.CREATED)
        .body(ApiResponse.success("WorkFlow Assignment created succesfully", response));

        }

    
    /**
        * update WorkFlow Template
        * GET /api/workflow-templates/{id}/assignments
    **/
    @GetMapping("/{workflowTemplateId}/assignments")
    public ResponseEntity<ApiResponse<List<WorkflowAssignmentResponse>>> getAllWorkflowAssignments() {
        return ResponseEntity.ok(
            ApiResponse.success(
                "workflow templates retrived",
                workflowAssignmentService.getAllWorkflowAssignments()
            )
        );
    }
    
}



