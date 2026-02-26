package com.brillian.signflow.controller;



import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Sort;

import com.brillian.signflow.dto.request.RejectRequestRequest;
import com.brillian.signflow.dto.request.create.CreateRequestRequest;
import com.brillian.signflow.dto.request.requestRequest.ApproveRequestRequest;
import com.brillian.signflow.dto.request.requestRequest.EscalationRequest;
import com.brillian.signflow.dto.request.requestRequest.ReassignRequest;
import com.brillian.signflow.dto.response.ApiResponse;
import com.brillian.signflow.dto.response.PageResponse;
import com.brillian.signflow.dto.response.RequestLogResponse;
import com.brillian.signflow.dto.response.requestResponse.RequestDetailResponse;
import com.brillian.signflow.dto.response.requestResponse.RequestResponse;
import com.brillian.signflow.model.enums.RequestStatus;
import com.brillian.signflow.security.UserPrincipal;
import com.brillian.signflow.service.AdminRequestService;
import com.brillian.signflow.service.RequestService;



import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
public class RequestController {
    private final RequestService requestService;
    private final AdminRequestService adminRequestService;

    /**
        * create new request
        * POST /api/request
    **/
   @PostMapping
   public ResponseEntity<ApiResponse<RequestResponse>> createRequest(
         @Valid @RequestBody CreateRequestRequest request, @AuthenticationPrincipal UserPrincipal user) {

            log.info("POST /api/requests");

            RequestResponse response = requestService.createRequest(request, user); 

            return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Request created Succesfullt",response));
        }

    /**
        * get my request
        * GET /api/request/me
    **/
   @GetMapping("/me")
   public ResponseEntity<ApiResponse<PageResponse<RequestResponse>>> getMyRequest(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

                log.info("POST /api/getRequest by me ");
                
                Pageable pageable = PageRequest.of(page, size);
                Page<RequestResponse> response = requestService.getMyRequest(user,pageable);

                return ResponseEntity.ok(
                    ApiResponse.success("get My Request",PageResponse.from(response))
                );
    }

    /**
        * get student request
        * GET /api/request/me
    **/
    @GetMapping("/{requestId}")
    public ResponseEntity<ApiResponse<RequestDetailResponse>> getStudentDoc(
        @PathVariable UUID requestId,
        @AuthenticationPrincipal UserPrincipal user) {
            log.info("GET /api/documents/student/{documentId}",requestId);
            
            RequestDetailResponse response = requestService.getRequestDetail(requestId, user);

            return ResponseEntity.ok(ApiResponse.success("Faculty retrieved", response));
        }
    
    /**
        * get student request
        * GET /api/request/{id}/logs
    **/
    @GetMapping("/{requestId}/logs")
    public ResponseEntity<ApiResponse<List<RequestLogResponse>>> getLogs(
        @PathVariable UUID requestId,
        @AuthenticationPrincipal UserPrincipal user) {
            log.info("GET /api/documents/student/{documentId}",requestId);
            
            List<RequestLogResponse> response = requestService.getLogsByRequestId(requestId, user);

            return ResponseEntity.ok(ApiResponse.success("Faculty retrieved", response));
        }


    /**
        * approve student request
        * POST /api/request/{id}/approve
    **/
   @PostMapping("/{requestId}/approve")
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<ApiResponse<RequestDetailResponse>> approvedRequest(
            @PathVariable UUID requestId,
            @Valid @RequestBody ApproveRequestRequest request,
            @AuthenticationPrincipal UserPrincipal user) {

        log.info("POST /api/request/{}/approve", requestId);

        RequestDetailResponse response = requestService.approvRequest(requestId, request, user);

        return ResponseEntity.ok(ApiResponse.success("Approved successfully",response));
    }
    
    /**
        * approve student request
        * POST /api/request/{id}/reject
    **/
   @PostMapping("/{requestId}/reject")
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<ApiResponse<RequestDetailResponse>> rejectRequest(
            @PathVariable UUID requestId,
            @Valid @RequestBody RejectRequestRequest request,
            @AuthenticationPrincipal UserPrincipal user) {

        log.info("POST /api/request/{}/approve", requestId);

        RequestDetailResponse response = requestService.rejectRequest(requestId, request, user);

        return ResponseEntity.ok(ApiResponse.success("Rejected successfully",response));
    }

    /**
        * approve student request
        * GET  /api/requests/pending
    **/
   @GetMapping("/pending")
    public ResponseEntity<Page<RequestResponse>> getPendingRequests(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {

        Page<RequestResponse> result =
                requestService.getPendingRequestByMe(currentUser, pageable);

        return ResponseEntity.ok(result);
    }
    
    /**
        * approve student request
        * GET  /api/requests/history
    **/
   @GetMapping("/history")
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<Page<RequestResponse>> getHistoryRequests(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false, name="status") RequestStatus status,
            Pageable pageable
    ) {

        Page<RequestResponse> result =
                requestService.getHistoryRequestByMe(currentUser,status, pageable);

        return ResponseEntity.ok(result);
    }
    
    /**
        * approve student request
        * GET  /api/requests/search?keyword=REQ2025&status=PENDING
    **/
   @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN','LECTURER')")
    public ResponseEntity<Page<RequestResponse>> searchRequests(
            @RequestParam(required = false, name="keyword") String keyword,
            @RequestParam(required = false, name="status") RequestStatus status,
            Pageable pageable
    ) {

        Page<RequestResponse> result =
                requestService.searchRequest(keyword,status, pageable);

        return ResponseEntity.ok(result);
    }
    
    /**
        * approve student request
        * GET  /api/requests/search?keyword=REQ2025&status=PENDING
    **/
   @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<RequestResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<RequestResponse> result =
                requestService.getAll(pageable);

        return ResponseEntity.ok(result);
    }


    /**
        * approve student request
        * GET  /api/requests/statistic
    **/
    // STUDENT & LECTURER
    @GetMapping("/statistics/me")
    @PreAuthorize("hasAnyRole('STUDENT','LECTURER')")
    public ResponseEntity<?> getMyStats(
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        return ResponseEntity.ok(requestService.getMyStatistics(currentUser));
    }

    // ADMIN
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getGlobalStats(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(adminRequestService.getGlobalStatistics(currentUser));
    }

    /**
        * approve student request
        * POST /api/requests/{id}/escalate
    **/
   @PostMapping("/{requestId}/escalate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RequestDetailResponse>> escalationRequest(
            @PathVariable UUID requestId,
            @Valid @RequestBody EscalationRequest request,
            @AuthenticationPrincipal UserPrincipal user) {

        log.info("POST /api/request/{}/escalate", requestId);

        RequestDetailResponse response = requestService.escalateRequest(requestId, request, user);

        return ResponseEntity.ok(ApiResponse.success("Escalation successfully",response));
    }
    
    /**
        * approve student request
        * POST /api/requests/{id}/reasign
    **/
   @PostMapping("/{requestId}/reassign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RequestDetailResponse>> reassignRequest(
            @PathVariable UUID requestId,
            @Valid @RequestBody ReassignRequest request,
            @AuthenticationPrincipal UserPrincipal user) {

        log.info("POST /api/request/{}/escalate", requestId);

        RequestDetailResponse response = requestService.reassignRequest(requestId, request, user);

        return ResponseEntity.ok(ApiResponse.success("Escalation successfully",response));
    }



}
