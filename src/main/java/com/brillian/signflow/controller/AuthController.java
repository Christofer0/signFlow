package com.brillian.signflow.controller;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.brillian.signflow.dto.request.LoginRequest;
import com.brillian.signflow.dto.request.RefreshTokenRequest;
import com.brillian.signflow.dto.request.RegisterLecturerRequest;
import com.brillian.signflow.dto.request.RegisterStudentRequest;
import com.brillian.signflow.dto.response.ApiResponse;
import com.brillian.signflow.dto.response.AuthResponse;
import com.brillian.signflow.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;

    /**
        * Register new student
        * POST /api/auth/register/student
    **/
   @PostMapping("/register/student")
   public ResponseEntity<ApiResponse<AuthResponse>> registerStudent(
        @Valid @RequestBody RegisterStudentRequest request) {

        log.info("POST /api/auth/register/student - Register student {}", request.getNomorInduk());            

        AuthResponse response = authService.registerStudent(request);

        return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(ApiResponse.success("Srudent registered successfully", response));
    }
    
    /**
        * Register new lecturer
        * POST /api/auth/register/lecturer
    **/
   @PostMapping("/register/lecturer")
   public ResponseEntity<ApiResponse<AuthResponse>> registerLecturer(
        @Valid @RequestBody RegisterLecturerRequest request) {

        log.info("POST /api/auth/register/lecturer - Register student {}", request.getNomorInduk());            

        AuthResponse response = authService.registerLecturer(request);

        return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(ApiResponse.success("Lecturer registered successfully", response));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
        @Valid @RequestBody LoginRequest request) {

        log.info("POST /api/auth/login - login attemp : {}", request.getNomorInduk());            

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(ApiResponse.success("Login succesful",response));

    }

    /**
     * Refresh access token using refresh token
     * POST /api/auth/refresh
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
        @Valid @RequestBody RefreshTokenRequest request) {

        log.info("POST /api/auth/refresh - Refresh token request");

        AuthResponse response = authService.refreshToken(request.getRefreshToken());

        return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully", response));
    }
}
