package com.brillian.signflow.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.brillian.signflow.dto.request.StudyProgramRequest;
import com.brillian.signflow.dto.response.ApiResponse;
import com.brillian.signflow.dto.response.LecturerStudyProgramResponse;
import com.brillian.signflow.dto.response.PageResponse;
import com.brillian.signflow.dto.response.StudyProgramResponse;
import com.brillian.signflow.service.LecturerStudyProgramService;
import com.brillian.signflow.service.StudyProgramService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/study-programs")
@RequiredArgsConstructor
public class StudyProgramController {

    private final StudyProgramService studyProgramService;
    private final LecturerStudyProgramService lecturerStudyProgramService;

    /** 
        * create new programStudy
        * POST /api/study-program 
    **/
   @PostMapping
   @PreAuthorize("hasRole('ADMIN')")
   public ResponseEntity<ApiResponse<StudyProgramResponse>> createStudyProgram(
    @Valid @RequestBody StudyProgramRequest request) {
        
        log.info("POST /api/study-program - create study-program {}", request.getName());

        StudyProgramResponse response = studyProgramService.createStudyProgram(request);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success("Faculty created succesfully",response));
    }
    
    /** 
        * get all programStudy
        * GET /api/study-programs 
    **/
   @GetMapping
   public ResponseEntity<ApiResponse<PageResponse<StudyProgramResponse>>> getAllStudyProgram(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
       
        log.info("POST /api/auth/create/faculty - Get ALL faculty ");            
        
        Sort sort = sortDir.equalsIgnoreCase("asc") 
                ? Sort.by(sortBy).ascending() 
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size,sort);
        Page<StudyProgramResponse> studyProgram = studyProgramService.getAllStudyProgram(pageable);

        return ResponseEntity.ok(
            ApiResponse.success("faculty retrieved", PageResponse.from(studyProgram))
        );
    }

    /** 
        * get all programStudy
        * GET /api/study-programs/{id}         
    **/    
   @GetMapping("/{studyProgramId}")
   public ResponseEntity<ApiResponse<StudyProgramResponse>> getProgramStudyById(
        @PathVariable UUID studyProgramId) {

        log.info("GET /api/study-programs/{}", studyProgramId);

        StudyProgramResponse response = studyProgramService.getStudyProgramById(studyProgramId);

        return ResponseEntity.ok(ApiResponse.success("Faculty retrieved", response));
   }

   /** 
        * get all programStudy
        * PUT /api/study-programs/{id}       
    **/ 
   @PutMapping("/{studyProgramId}")
   public ResponseEntity<ApiResponse<StudyProgramResponse>> updateStudyProgram(
        @PathVariable UUID studyProgramId,
        @Valid @RequestBody StudyProgramRequest request) {
            log.info("PUT /api/study-programs/{}",studyProgramId);

            StudyProgramResponse response = studyProgramService.updateStudyProgram(studyProgramId, request);

            return ResponseEntity.ok(ApiResponse.success("Study Perogram update", response));
        }

    /**
        * soft delete study program by id
        * DELETE /api/study-programs/{id}          (Soft delete - Admin)
    **/
   @DeleteMapping("/{studyProgramId}")
   @PreAuthorize("hasRole('ADMIN')")
   public ResponseEntity<ApiResponse<Void>> softDeleteFaculty(
    @PathVariable UUID studyProgramId
   ){
        log.info("DELETE /api/study-programs/{}",studyProgramId);

        studyProgramService.softDeleteFaculty(studyProgramId);

        return ResponseEntity.ok(ApiResponse.success("Study Program deleted (soft)", null));
   }

   /**
        * searching studyProgram
        * GET    /api/study-programs/search        (Search by keyword)
    **/
   @GetMapping("/search")
   public ResponseEntity<ApiResponse<PageResponse<StudyProgramResponse>>> searchStudyProgram(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        log.info("GET    /api/study-programs/search : {}", keyword);

        Pageable pageable = PageRequest.of(page, size,  Sort.by("name").ascending());
        Page<StudyProgramResponse> studyProgram = studyProgramService.searchStudyProgram(keyword,pageable);

        return ResponseEntity.ok(
            ApiResponse.success("StudyProgram retrieved", PageResponse.from(studyProgram))
        );
    }

    /**
        * GET /api/study-programs/{id}/lecturers
    */
    @GetMapping("/{studyProgramId}/lecturers")
    public ResponseEntity<ApiResponse<PageResponse<LecturerStudyProgramResponse>>> getLecturersByStudyProgramId(
            @PathVariable UUID studyProgramId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        Pageable pageable = PageRequest.of(page, size);
        Page<LecturerStudyProgramResponse> lecturers =
                lecturerStudyProgramService.getLecturersByStudyProgramId(studyProgramId, pageable);

        return ResponseEntity.ok(
                ApiResponse.success("Lecturers retrieved", PageResponse.from(lecturers))
        );
    }

   

}
