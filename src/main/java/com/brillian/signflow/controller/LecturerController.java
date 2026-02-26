package com.brillian.signflow.controller;

import com.brillian.signflow.dto.request.update.UpdateLecturerProfileRequest;
import com.brillian.signflow.dto.response.ApiResponse;
import com.brillian.signflow.dto.response.LecturerResponse;
import com.brillian.signflow.dto.response.LecturerStudyProgramResponse;
import com.brillian.signflow.dto.response.PageResponse;
import com.brillian.signflow.dto.response.UploadSignatureReponse;
import com.brillian.signflow.security.UserPrincipal;
import com.brillian.signflow.service.LecturerService;
import com.brillian.signflow.service.LecturerStudyProgramService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/lecturers")
@RequiredArgsConstructor
public class LecturerController {

    private final LecturerService lecturerService;
    private final LecturerStudyProgramService lecturerStudyProgramService;

    /**
     * Get current lecturer profile
     * GET /api/lecturers/me
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<ApiResponse<LecturerResponse>> getCurrentLecturer(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        log.info("GET /api/lecturers/me - User: {}", currentUser.getId());
        
        LecturerResponse response = lecturerService.getLecturerByUserId(currentUser.getId());
        
        return ResponseEntity.ok(ApiResponse.success("Lecturer profile retrieved", response));
    }

    /**
     * Get lecturer by ID
     * GET /api/lecturers/{lecturerId}
     */
    @GetMapping("/{lecturerId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER', 'STUDENT')")
    public ResponseEntity<ApiResponse<LecturerResponse>> getLecturerById(
            @PathVariable UUID lecturerId) {
        
        log.info("GET /api/lecturers/{}", lecturerId);
        
        LecturerResponse response = lecturerService.getLecturerById(lecturerId);
        
        return ResponseEntity.ok(ApiResponse.success("Lecturer retrieved", response));
    }

    /**
     * Get lecturer by nomor induk
     * GET /api/lecturers/nomor-induk/{nomorInduk}
     */
    @GetMapping("/nomor-induk/{nomorInduk}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER', 'STUDENT')")
    public ResponseEntity<ApiResponse<LecturerResponse>> getLecturerByNomorInduk(
            @PathVariable String nomorInduk) {
        
        log.info("GET /api/lecturers/nomor-induk/{}", nomorInduk);
        
        LecturerResponse response = lecturerService.getLecturerByNomorInduk(nomorInduk);
        
        return ResponseEntity.ok(ApiResponse.success("Lecturer retrieved", response));
    }

    /**
     * Get all lecturers with pagination
     * GET /api/lecturers?page=0&size=10&sort=name,asc
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<ApiResponse<PageResponse<LecturerResponse>>> getAllLecturers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        log.info("GET /api/lecturers - Page: {}, Size: {}", page, size);
        
        Sort sort = sortDir.equalsIgnoreCase("asc") 
                ? Sort.by(sortBy).ascending() 
                : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<LecturerResponse> lecturers = lecturerService.getAllLecturers(pageable);
        
        return ResponseEntity.ok(
            ApiResponse.success("Lecturers retrieved", PageResponse.from(lecturers))
        );
    }

    /**
     * Get active lecturers only
     * GET /api/lecturers/active?page=0&size=10
     */
    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<ApiResponse<PageResponse<LecturerResponse>>> getActiveLecturers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        log.info("GET /api/lecturers/active");
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<LecturerResponse> lecturers = lecturerService.getActiveLecturers(pageable);
        
        return ResponseEntity.ok(
            ApiResponse.success("Active lecturers retrieved", PageResponse.from(lecturers))
        );
    }

    /**
     * Search lecturers
     * GET /api/lecturers/search?keyword=john&page=0&size=10
     */
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<ApiResponse<PageResponse<LecturerResponse>>> searchLecturers(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        log.info("GET /api/lecturers/search - Keyword: {}", keyword);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<LecturerResponse> lecturers = lecturerService.searchLecturers(keyword, pageable);
        
        return ResponseEntity.ok(
            ApiResponse.success("Lecturers retrieved", PageResponse.from(lecturers))
        );
    }

    /**
     * Update lecturer profile
     * PUT /api/lecturers/me
     */
    @PutMapping("/me")
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<ApiResponse<LecturerResponse>> updateProfile(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody UpdateLecturerProfileRequest request) {
        
        log.info("PUT /api/lecturers/me - User: {}", currentUser.getId());
        
        LecturerResponse lecturer = lecturerService.getLecturerByUserId(currentUser.getId());
        LecturerResponse response = lecturerService.updateProfile(lecturer.getId(), request);
        
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", response));
    }

    /**
     * Update lecturer profile by ID (Admin only)
     * PUT /api/lecturers/{lecturerId}
     */
    @PutMapping("/{lecturerId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<LecturerResponse>> updateLecturerProfile(
            @PathVariable UUID lecturerId,
            @Valid @RequestBody UpdateLecturerProfileRequest request) {
        
        log.info("PUT /api/lecturers/{}", lecturerId);
        
        LecturerResponse response = lecturerService.updateProfile(lecturerId, request);
        
        return ResponseEntity.ok(ApiResponse.success("Lecturer profile updated", response));
    }


    // tambahan
    /**
        * get program by lecturer
        * GET /api/lecturers/{lecturerId}/programs 
    **/
   @GetMapping("/{lecturerId}/programs")
   public ResponseEntity<ApiResponse<PageResponse<LecturerStudyProgramResponse>>> getLecturerProgramByLecturerId(
        @PathVariable UUID lecturerId,
        @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

            log.info("GET /api/auth/ - Get ALL Lecturer-programs ");

            Sort sort = sortDir.equalsIgnoreCase("asc") 
                ? Sort.by(sortBy).ascending() 
                : Sort.by(sortBy).descending();
            
            Pageable pageable = PageRequest.of(page, size,sort);
            Page<LecturerStudyProgramResponse> response = lecturerStudyProgramService.getLecturerProgramByLecturerId(lecturerId,pageable);

            return ResponseEntity.ok(ApiResponse.success("Lecturer programs", PageResponse.from(response)));
        }

    // CRUD SIGNATURE
    /**
        * uploads Signature by lecturer
        * POST /api/lecturers/me/signature
    **/
    @PostMapping("/me/signature")
    @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<?> uploadSignature(
        @RequestParam("file") MultipartFile file,
        @AuthenticationPrincipal UserPrincipal auth) {
            
            UploadSignatureReponse response = lecturerService.uploadSignature(auth, file);

            return ResponseEntity.ok(ApiResponse.success("lecturer upload signature", response));
        }

    
    /**
        * get Signature by lecturer
        * GET /api/lecturers/me/signature
    **/
   @GetMapping("/me/signature")
   @PreAuthorize("hasRole('LECTURER')")
   public ResponseEntity<ApiResponse<UploadSignatureReponse>> getMySignature(
        @AuthenticationPrincipal UserPrincipal auth ) {
            
            UploadSignatureReponse response = lecturerService.getSignature(auth);

            return ResponseEntity.ok(ApiResponse.success("lecturer get signature", response));

        }

    /**
        * get Signature by lecturer
        * GET /api/lecturers/me/signature
    **/
   @PutMapping("me/signature")
   @PreAuthorize("hasRole('LECTURER')")
    public ResponseEntity<ApiResponse<UploadSignatureReponse>> editSignature(
        @RequestParam("file") MultipartFile file,
        @AuthenticationPrincipal UserPrincipal auth) {
            
            UploadSignatureReponse response = lecturerService.updateSignature(file, auth);

            return ResponseEntity.ok(ApiResponse.success("lecturer get signature", response));
        }
    

}


// POST /api/lecturers/me/signature        → upload TTD
// PUT  /api/lecturers/me/signature        → update TTD
// GET  /api/lecturers/me/signature        → lihat TTD
// DELETE /api/lecturers/me/signature      → hapus TTD (opsional)
