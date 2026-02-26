package com.brillian.signflow.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.brillian.signflow.dto.request.create.CreateLecturerStudyProgramRequest;
import com.brillian.signflow.dto.request.update.UpdateLecturerStudyProgramRequest;
import com.brillian.signflow.dto.response.ApiResponse;
import com.brillian.signflow.dto.response.LecturerStudyProgramResponse;
import com.brillian.signflow.dto.response.PageResponse;
import com.brillian.signflow.service.LecturerStudyProgramService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/lecturer-programs")
@RequiredArgsConstructor
public class LecturerStudyProgramController {
    
    private final LecturerStudyProgramService lecturerStudyProgramService;

    /**
        * create new lecturer-programs
        * POST /api/lecturer-programs
    **/
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<LecturerStudyProgramResponse>> createFaculty(
        @Valid @RequestBody CreateLecturerStudyProgramRequest request) {
        
        log.info("POST /api/faculty - create Lecturer Assignment {}", request.getLecturerId());            

        LecturerStudyProgramResponse response = lecturerStudyProgramService.createLecturerStudyProgram(request);

        return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(ApiResponse.success("Faculty created succesfully", response));
    }

    /**
        * get all faculty
        * GET /api/lecturer-programs/
    **/
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<LecturerStudyProgramResponse>>> getAllLecturerStudyProgram(
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "10") int size,
                @RequestParam(defaultValue = "createdAt") String sortBy,
                @RequestParam(defaultValue = "desc") String sortDir) {
        
            log.info("GET /api/lecturer-programs - Get ALL lecturer-programs ");            
            
            Sort sort = sortDir.equalsIgnoreCase("asc") 
                    ? Sort.by(sortBy).ascending() 
                    : Sort.by(sortBy).descending();

            Pageable pageable = PageRequest.of(page, size,sort);
            Page<LecturerStudyProgramResponse> faculties = lecturerStudyProgramService.getAllLecturerStudyProgram(pageable);

            return ResponseEntity.ok(
                ApiResponse.success("faculty retrieved", PageResponse.from(faculties))
            );
    }
    
    
    /**
        * get lecturer by studyProgramId
        * PUT /api/lecturer-programs/{id}
    **/
   @PutMapping("/{lecturerProgramId}")
   @PreAuthorize("hasAnyRole('ADMIN')")
   public ResponseEntity<ApiResponse<LecturerStudyProgramResponse>> updateAssignment(
        @PathVariable UUID lecturerProgramId,
        @Valid @RequestBody UpdateLecturerStudyProgramRequest request) {
            log.info("PUT /api/lecturer-programs/{lecturerProgramId}", lecturerProgramId);

            LecturerStudyProgramResponse response = lecturerStudyProgramService.updateAssignment(lecturerProgramId, request);

            return ResponseEntity.ok(ApiResponse.success("Assignment updated succesfully", response));
        }

    
    @PatchMapping("/{lecturerProgramId}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> softDeleteAssignment(
        @PathVariable UUID lecturerProgramId) {
            log.info("PATCH /api/lecturer-programs/{id}",lecturerProgramId);

            lecturerStudyProgramService.softDelete(lecturerProgramId);

            return ResponseEntity.ok(ApiResponse.success("lecturer programs softDelete done",null));
        }

    @GetMapping("/{isStructural}")
    public ResponseEntity<ApiResponse<PageResponse<LecturerStudyProgramResponse>>> getLecturerProgramStructural(
        @RequestParam(required = false, defaultValue = "true") Boolean active,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size ) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<LecturerStudyProgramResponse> data = lecturerStudyProgramService.getStructuralActive(active, pageable);

        return ResponseEntity.ok(
                ApiResponse.success("Structural positions retrieved", PageResponse.from(data))
        );

    }

}

// POST   /api/lecturer-programs                     (Assign lecturer to program - Admin)
// GET    /api/lecturer-programs                     (List all assignments)
// GET    /api/lecturers/{id}/programs               (Get programs by lecturer)
// GET    /api/study-programs/{id}/lecturers         (Get lecturers by program)
// PUT    /api/lecturer-programs/{id}                (Update assignment - Admin)
// DELETE /api/lecturer-programs/{id}                (End assignment - Admin)
// GET    /api/lecturer-programs/structural          (Get structural positions)