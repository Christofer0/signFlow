package com.brillian.signflow.controller;

import com.brillian.signflow.dto.request.update.UpdateStudentProfileRequest;
import com.brillian.signflow.dto.response.ApiResponse;
import com.brillian.signflow.dto.response.PageResponse;
import com.brillian.signflow.dto.response.StudentResponse;
import com.brillian.signflow.security.UserPrincipal;
import com.brillian.signflow.service.StudentService;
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

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    /**
     * Get current student profile
     * GET /api/students/me
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<StudentResponse>> getCurrentStudent(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        log.info("GET /api/students/me - User: {}", currentUser.getId());
        
        StudentResponse response = studentService.getStudentByUserId(currentUser.getId());
        
        return ResponseEntity.ok(ApiResponse.success("Student profile retrieved", response));
    }

    /**
     * Get student by ID
     * GET /api/students/{studentId}
     */
    @GetMapping("/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public ResponseEntity<ApiResponse<StudentResponse>> getStudentById(
            @PathVariable UUID studentId) {
        
        log.info("GET /api/students/{}", studentId);
        
        StudentResponse response = studentService.getStudentById(studentId);
        
        return ResponseEntity.ok(ApiResponse.success("Student retrieved", response));
    }

    /**
     * Get student by nomor induk
     * GET /api/students/nomor-induk/{nomorInduk}
     */
    @GetMapping("/nomor-induk/{nomorInduk}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public ResponseEntity<ApiResponse<StudentResponse>> getStudentByNomorInduk(
            @PathVariable String nomorInduk) {
        
        log.info("GET /api/students/nomor-induk/{}", nomorInduk);
        
        StudentResponse response = studentService.getStudentByNomorInduk(nomorInduk);
        
        return ResponseEntity.ok(ApiResponse.success("Student retrieved", response));
    }

    /**
     * Get all students with pagination
     * GET /api/students?page=0&size=10&sort=createdAt,desc
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public ResponseEntity<ApiResponse<PageResponse<StudentResponse>>> getAllStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        log.info("GET /api/students - Page: {}, Size: {}", page, size);
        
        Sort sort = sortDir.equalsIgnoreCase("asc") 
                ? Sort.by(sortBy).ascending() 
                : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<StudentResponse> students = studentService.getAllStudents(pageable);
        
        return ResponseEntity.ok(
            ApiResponse.success("Students retrieved", PageResponse.from(students))
        );
    }

    /**
     * Get students by study program
     * GET /api/students/study-program/{studyProgramId}?page=0&size=10
     */
    @GetMapping("/study-program/{studyProgramId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public ResponseEntity<ApiResponse<PageResponse<StudentResponse>>> getStudentsByStudyProgram(
            @PathVariable UUID studyProgramId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        log.info("GET /api/students/study-program/{}", studyProgramId);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<StudentResponse> students = studentService.getStudentsByStudyProgram(studyProgramId, pageable);
        
        return ResponseEntity.ok(
            ApiResponse.success("Students retrieved", PageResponse.from(students))
        );
    }

    /**
     * Get students by batch year
     * GET /api/students/batch/{batchYear}?page=0&size=10
     */
    @GetMapping("/batch/{batchYear}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public ResponseEntity<ApiResponse<PageResponse<StudentResponse>>> getStudentsByBatchYear(
            @PathVariable Integer batchYear,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        log.info("GET /api/students/batch/{}", batchYear);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<StudentResponse> students = studentService.getStudentsByBatchYear(batchYear, pageable);
        
        return ResponseEntity.ok(
            ApiResponse.success("Students retrieved", PageResponse.from(students))
        );
    }

    /**
     * Search students
     * GET /api/students/search?keyword=john&page=0&size=10
     */
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public ResponseEntity<ApiResponse<PageResponse<StudentResponse>>> searchStudents(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        log.info("GET /api/students/search - Keyword: {}", keyword);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<StudentResponse> students = studentService.searchStudents(keyword, pageable);
        
        return ResponseEntity.ok(
            ApiResponse.success("Students retrieved", PageResponse.from(students))
        );
    }

    /**
     * Update student profile
     * PUT /api/students/me
     */
    @PutMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<StudentResponse>> updateProfile(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody UpdateStudentProfileRequest request) {
        
        log.info("PUT /api/students/me - User: {}", currentUser.getId());
        
        StudentResponse student = studentService.getStudentByUserId(currentUser.getId());
        StudentResponse response = studentService.updateProfile(student.getId(), request);
        
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", response));
    }

    /**
     * Update student profile by ID (Admin only)
     * PUT /api/students/{studentId}
     */
    @PutMapping("/{studentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<StudentResponse>> updateStudentProfile(
            @PathVariable UUID studentId,
            @Valid @RequestBody UpdateStudentProfileRequest request) {
        
        log.info("PUT /api/students/{}", studentId);
        
        StudentResponse response = studentService.updateProfile(studentId, request);
        
        return ResponseEntity.ok(ApiResponse.success("Student profile updated", response));
    }
}