package com.brillian.signflow.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.brillian.signflow.dto.request.update.UpdateWorkflowAssignmentRequest;
import com.brillian.signflow.dto.response.ApiResponse;
import com.brillian.signflow.dto.response.WorkflowAssignmentResponse;
import com.brillian.signflow.service.WorkflowAssignmentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/workflow-assignments")
@RequiredArgsConstructor
public class WorkflowAssignmentController {

    private final WorkflowAssignmentService workflowAssignmentService;

    /**
        * update WorkFlow Assignment
        * PUT    /api/workflow-assignments/{id}
    **/
   @PutMapping("/{workflowAssignmentId}")
   @PreAuthorize("hasRole('ADMIN')")
   public ResponseEntity<ApiResponse<Object>> updateAssignment(
        @PathVariable UUID workflowAssignmentId,
        @Valid @RequestBody UpdateWorkflowAssignmentRequest request) {
            log.info("PUT    /api/workflow-assignments/{}",workflowAssignmentId);

            WorkflowAssignmentResponse response = workflowAssignmentService.updateWorkflowAssignment(
                workflowAssignmentId, request);
            
            return ResponseEntity.ok(ApiResponse.success("Worflow Assignment", response));
        }
    
    /**
        * update WorkFlow Assignment
        * DELETE /api/workflow-assignments/{id}
    **/
    @DeleteMapping("/{workflowAssignmentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> softDeleteAssignment(
        @PathVariable UUID workflowAssignmentId) {
            log.info("DELETE /api/workflow-assignments/{}",workflowAssignmentId);

            workflowAssignmentService.softDelete(workflowAssignmentId);

            return ResponseEntity.ok(ApiResponse.success("workflow-assignments (softDelete)",null));
        }
    

    
}



// DELETE /api/workflow-assignments/{id}             (Remove assignment - Admin)       
