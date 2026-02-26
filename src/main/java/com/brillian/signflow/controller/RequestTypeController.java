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

import com.brillian.signflow.dto.request.create.CreateRequestTypeRequest;
import com.brillian.signflow.dto.request.update.UpdateRequestTypeRequest;
import com.brillian.signflow.dto.response.ApiResponse;
import com.brillian.signflow.dto.response.RequestTypeResponse;
import com.brillian.signflow.service.RequestTypeService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/request-types")
@RequiredArgsConstructor
public class RequestTypeController {
    private final RequestTypeService requestTypeService;

    /**
        * create new request-type
        * POST /api/request-types
    **/
   @PostMapping
   @PreAuthorize("hasRole('ADMIN')")
   public ResponseEntity<ApiResponse<RequestTypeResponse>> createRequestType(
    @Valid @RequestBody CreateRequestTypeRequest request) {
        log.info("POST /api/requset-types - create Requesttype {}", request.getName());

        RequestTypeResponse response = requestTypeService.createRequestType(request);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success("Request type is created", response));
    }

    /**
        * get all request-type
        * GET /api/request-types
    **/
   @GetMapping
   public ResponseEntity<ApiResponse<List<RequestTypeResponse>>> getAllRequestTypes() {
        return ResponseEntity.ok(
            ApiResponse.success(
                "RequestType retrived",
                requestTypeService.getAllRequestTypes()
            )
        );
   }

    /**
        * get by ID request-type
        * GET /api/request-types/{Id}
    **/
   @GetMapping("/{requestTypeId}")
   public ResponseEntity<ApiResponse<RequestTypeResponse>> getRequestTypeById(
        @PathVariable UUID requestTypeId) {
            log.info("GET /api/request-types/id");

            RequestTypeResponse response = requestTypeService.getRequestTypeById(requestTypeId);

            return ResponseEntity.ok(ApiResponse.success("requestType retrieved", response));
        }

    /**
        * update by ID request-type
        * PUT /api/request-types/{Id}
    **/
   @PutMapping("/{requestTypeId}")
   @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Object>> updateAssignment(
        @PathVariable UUID requestTypeId,
        @Valid @RequestBody UpdateRequestTypeRequest request) {
            log.info("PUT    /api/workflow-assignments/{}",requestTypeId);

            RequestTypeResponse response = requestTypeService.updateRequestType(
                requestTypeId, request);
            
            return ResponseEntity.ok(ApiResponse.success("Worflow Assignment", response));
        }

    /**
        * update WorkFlow Assignment
        * DELETE /api/workflow-assignments/{id}
    **/
    @DeleteMapping("/{requestTypeId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> softDeleteAssignment(
        @PathVariable UUID requestTypeId) {
            log.info("DELETE /api/workflow-assignments/{}",requestTypeId);

            requestTypeService.softDelete(requestTypeId);

            return ResponseEntity.ok(ApiResponse.success("workflow-assignments (softDelete)",null));
        }
}


// POST   /api/request-types           (Create type - Admin)
// GET    /api/request-types           (List all)
// GET    /api/request-types/{id}      (Get by ID)
// PUT    /api/request-types/{id}      (Update - Admin)
// DELETE /api/request-types/{id}      (Deactivate - Admin)
