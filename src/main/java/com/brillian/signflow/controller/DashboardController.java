package com.brillian.signflow.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.brillian.signflow.dto.response.ApiResponse;
import com.brillian.signflow.dto.response.view.LecturerDashboardResponse;
import com.brillian.signflow.security.UserPrincipal;
import com.brillian.signflow.service.LecturerService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final LecturerService lecturerService;

    /**
    * get my request
    * GET /api/dashboard/lecturer/me        
    **/
   @GetMapping("/lecturer/me")
   @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<ApiResponse<LecturerDashboardResponse>> getDashboard(
        @AuthenticationPrincipal UserPrincipal user){
            log.info("POST /api/dashboard lecturer by me ");

            LecturerDashboardResponse response = lecturerService.getMyDashboard(user);

            return ResponseEntity.ok(
                ApiResponse.success("get My Notifications",response)
            );
    }
    
    /**
    * get my request
    * GET    /api/dashboard/lecturer/{id}       (Specific lecturer - Admin)
    **/ 
   @GetMapping("/lecturer/{lecturerId}")
   @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<LecturerDashboardResponse>> getLecturerDashboard(
        @PathVariable UUID lecturerId){
            log.info("POST /api/dashboard lecturer by me ");

            LecturerDashboardResponse response = lecturerService.getDashboardById(lecturerId);

            return ResponseEntity.ok(
                ApiResponse.success("get Lecturer Dashboard id ",response)
            );
    }


}

