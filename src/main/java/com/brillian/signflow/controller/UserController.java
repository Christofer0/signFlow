package com.brillian.signflow.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.brillian.signflow.dto.request.AssignRoleRequest;
import com.brillian.signflow.dto.request.ChangePasswordRequest;
import com.brillian.signflow.dto.request.RemoveRoleRequest;
import com.brillian.signflow.dto.response.ApiResponse;
import com.brillian.signflow.dto.response.PageResponse;
import com.brillian.signflow.dto.response.UserResponse;
import com.brillian.signflow.security.UserPrincipal;
import com.brillian.signflow.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    /**
     * Get current user profile
     * GET /api/users/me
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(
        @AuthenticationPrincipal UserPrincipal currentUser) {
            log.info("GET /api/users/me - User: {}", currentUser.getId());

            UserResponse response = userService.getUserById(currentUser.getId());

            return ResponseEntity.ok(ApiResponse.success("User profile retrieved",response));
        }

    /**
    * Get user by ID (Admin only)
    * GET /api/users/{userId}
    */
   @GetMapping("/{userId}")
   @PreAuthorize("hasRole('ADMIN')")
   public ResponseEntity<ApiResponse<UserResponse>> getUserById(
        @PathVariable UUID userId) {
            log.info("GET /api/users/{} - Get user by ID", userId);

            UserResponse response = userService.getUserById(userId);

            return ResponseEntity.ok(ApiResponse.success("User retrieved", response));

    }

    /**
     * Get user by nomor induk (Admin only)
     * GET /api/users/nomor-induk/{nomorInduk}
     */
    @GetMapping("/nomor-induk/{nomorInduk}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> getUserByNomorInduk(
        @PathVariable String nomorInduk) {
            log.info("GET /api/users/nomor-induk/{} - Get user by nomor induk", nomorInduk);

            UserResponse response = userService.getUserByNomorInduk(nomorInduk);

            return ResponseEntity.ok(ApiResponse.success("User retrieved", response));

    }
    
    /**
     * Get all users with pagination (Admin only)
     * GET /api/users?page=0&size=10&sort=createdAt,desc
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "0") String sortDir) {
        
        log.info("GET /api/users - Page: {}, Size: {}", page, size);
        
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size,sort);
        Page<UserResponse> users = userService.getAllUsers(pageable);

        return ResponseEntity.ok(
            ApiResponse.success("Users retrieved",PageResponse.from(users))
        );
        
    }

    /**
     * Assign role to user (Admin only)
     * POST /api/users/assign-role
     */
    @PostMapping("/assign-role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> assignRole(
            @Valid @RequestBody AssignRoleRequest request) {

        log.info("POST /api/users/assign-role - User: {}, Role: {}", 
            request.getUserId(), request.getRoleName());
        
        UserResponse response = userService.assignRole(request);

        return ResponseEntity.ok(ApiResponse.success("Role assigned succesfully", response));
    }
    
    /**
     * Remove role from user (Admin only)
     * POST /api/users/remove-role
     */
    @PostMapping("/remove-role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> removeRole(
            @Valid @RequestBody RemoveRoleRequest request) {

        log.info("POST /api/users/remove-role - User: {}, Role: {}", 
            request.getUserId(), request.getRoleName());
        
        UserResponse response = userService.removeRole(request);

        return ResponseEntity.ok(ApiResponse.success("Role assigned succesfully", response));
    }

    /**
     * Change password
     * PUT /api/users/change-password
     */
    @PutMapping("/chage-password")
    public ResponseEntity<ApiResponse<Object>> changePassword(
        @AuthenticationPrincipal UserPrincipal currentUser,
        @Valid @RequestBody ChangePasswordRequest request
    ){
        log.info("PUT /api/users/change-password - User: {}", currentUser.getId());

        userService.changePassword(currentUser.getId(), request);

        return ResponseEntity.ok(ApiResponse.success("Password changesuccesfully"));
    }

    /**
     * Deactive User (Admin)
     * POST /api/users/{userId}/deactive
     */
    @PutMapping("/{userId}/{deactivate}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Object>> deactivateUser(@PathVariable UUID userId){
        log.info("PUT /api/users/deactivate - User: {}",userId);

        userService.deactivateUser(userId);

        return ResponseEntity.ok(ApiResponse.success("deactivate user succesfully "));
    }

    /**
     * Activate User (Admin)
     * POST /api/users/{userId}/activate
     */
    @PutMapping("/{userId}/{activate}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Object>> activateUser(@PathVariable UUID userId){
        log.info("PUT /api/users/deactivate - User: {}",userId);

        userService.activateUser(userId);

        return ResponseEntity.ok(ApiResponse.success("deactivate user succesfully "));
    }

    
        


    

}
