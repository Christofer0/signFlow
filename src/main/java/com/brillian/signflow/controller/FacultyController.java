package com.brillian.signflow.controller;

import java.util.UUID;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.brillian.signflow.dto.request.FacultyRequest;
import com.brillian.signflow.dto.response.ApiResponse;
import com.brillian.signflow.dto.response.FacultyResponse;
import com.brillian.signflow.dto.response.PageResponse;
import com.brillian.signflow.service.FacultyService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;


@Slf4j
@RestController
@RequestMapping("/api/faculties")
@RequiredArgsConstructor
public class FacultyController {
    private final FacultyService facultyService;

    /**
        * create new faculty
        * POST /api/faculty/create/faculty
    **/

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FacultyResponse>> createFaculty(
        @Valid @RequestBody FacultyRequest request) {
        
        log.info("POST /api/faculty - create faculty {}", request.getName());            

        FacultyResponse response = facultyService.createFaculty(request);

        return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(ApiResponse.success("Faculty created succesfully", response));
    }

    /**
        * get all faculty
        * GET /api/faculties/
    **/
   @GetMapping
   public ResponseEntity<ApiResponse<PageResponse<FacultyResponse>>> getAllFaculties(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
       
        log.info("POST /api/auth/create/faculty - Get ALL faculty ");            
        
        Sort sort = sortDir.equalsIgnoreCase("asc") 
                ? Sort.by(sortBy).ascending() 
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size,sort);
        Page<FacultyResponse> faculties = facultyService.getAllFaculties(pageable);

        return ResponseEntity.ok(
            ApiResponse.success("faculty retrieved", PageResponse.from(faculties))
        );
   }

    /**
        * get faculty by id
        * GET /api/faculties/{id}
    **/
   @GetMapping("/{facultyId}")
   public ResponseEntity<ApiResponse<FacultyResponse>> getFacultyById(
        @PathVariable UUID facultyId) {
            
            log.info("GET /api/faculties/{}", facultyId);

            FacultyResponse response = facultyService.getFacultyById(facultyId);

            return ResponseEntity.ok(ApiResponse.success("Faculty retrieved", response));

        }

    
    /**
        * update faculty by id
        * PUT /api/faculties/{id}
    **/
    @PutMapping("/{facultyId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FacultyResponse>> updateFaculty(
        @PathVariable UUID facultyId,
        @Valid @RequestBody FacultyRequest facultyRequest) {

            log.info("PUT /api/faculties/{}",facultyId);

            FacultyResponse response = facultyService.updateFaculty(facultyId, facultyRequest);

            return ResponseEntity.ok(ApiResponse.success("Faculty update", response));
        }

    
    /**
        * soft delete faculty by id
        * DELETE /api/faculties/{id} 
    **/
   @DeleteMapping("/{facultyId}")
   @PreAuthorize("hasRole('ADMIN')")
   public ResponseEntity<ApiResponse<Void>> softDeleteFaculty(
    @PathVariable UUID facultyId
   ){
        log.info("DELETE /api/faculties/{}",facultyId);

        facultyService.softDeleteFaculty(facultyId);

        return ResponseEntity.ok(ApiResponse.success("Faculty deleted (soft)", null));
   }

   /**
        * get study program by faculty
        * GET /api/faculties/{id}/programs
    **/
   @GetMapping("/{facultyId}/programs")
   public ResponseEntity<ApiResponse<FacultyResponse>> getStudyProgramByFaculty(
        @PathVariable UUID facultyId) {
            
            log.info("GET /api/faculties/{}", facultyId);

            FacultyResponse response = facultyService.getStudyProgramByFaculty(facultyId);

            return ResponseEntity.ok(ApiResponse.success("Faculty retrieved", response));

        }
    
}
