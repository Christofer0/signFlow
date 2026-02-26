package com.brillian.signflow.controller;

import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.brillian.signflow.dto.request.create.CreateDocumentRequest;
import com.brillian.signflow.dto.response.ApiResponse;
import com.brillian.signflow.dto.response.DocumentResponse;
import com.brillian.signflow.dto.response.PageResponse;
import com.brillian.signflow.security.UserPrincipal;
import com.brillian.signflow.service.DocumentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {
    
    private final DocumentService documentService;
    // private final StudentService studentService;

    /**
        * create new lecturer-programs
        * POST /api/lecturer-programs
    **/
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        public ResponseEntity<ApiResponse<DocumentResponse>> upload(
                @RequestParam("title") String title,
                @RequestParam("file") MultipartFile file,
                @AuthenticationPrincipal UserPrincipal user
        ) {
            CreateDocumentRequest req = new CreateDocumentRequest();
            req.setTitle(title);

            DocumentResponse response = documentService.createDocument(req,file,user.getNomorInduk());

            return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Documents upload succesfullly",response));
        }

    /**
        * get my Documents - students
        * GET /api/documents/me
    **/
    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('STUDENT')")
    public ResponseEntity<ApiResponse<PageResponse<DocumentResponse>>> getDocumentByMe(
        @AuthenticationPrincipal UserPrincipal currentUser,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size ) {
            log.info("GET /api/document/me - User: {}", currentUser.getId());

            Pageable pageable = PageRequest.of(page, size);
            Page<DocumentResponse>  response = documentService.getDocumentByMe(currentUser.getNomorInduk(), pageable);

            return ResponseEntity.ok(ApiResponse.success("Document GET ME DONE",PageResponse.from(response)));
        }

    
    /**
        * get my Documents - students
        * GET /api/documents/{id}
    **/
   @GetMapping("/{studentId}")
   public ResponseEntity<ApiResponse<PageResponse<DocumentResponse>>> getDocumentByStudentId(
            @PathVariable UUID studentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
       log.info("GET /api/document/{studentId}} - User: {}",studentId);

        Pageable pageable = PageRequest.of(page, size);
        Page<DocumentResponse>  response = documentService.getDocumentByStudentId(studentId,pageable);
        
        return ResponseEntity.ok(ApiResponse.success("Document Get by Student Id",PageResponse.from(response)));
   }
   
    /**
     * Download Document
     * GET /api/documents/{documentId}/download
    */
    @GetMapping("/{documentId}/download")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable UUID documentId,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        log.info("GET /api/documents/{}/download - User: {}",
                documentId, currentUser.getId());

        return documentService.downloadDocument(documentId, currentUser);
    }

     /**
     * Download Document
     * DELETE /api/documents/{documentId}/download
    */
   @DeleteMapping("/{documentId}")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(
            @PathVariable UUID documentId,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        log.info("DELETE /api/documents/{} - User: {}",
                documentId, currentUser.getId());

        documentService.deleteDocument(documentId, currentUser);

        return ResponseEntity.ok(ApiResponse.success("Document DELETE DONE",null));
    }

    /**
     * GET Document
     * GET /api/documents/student/{documentId}
     * get all document student by studentId
    */
    @GetMapping("student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN','LECTURER')")
    public ResponseEntity<ApiResponse<PageResponse<DocumentResponse>>> getStudentDoc(
        @PathVariable UUID studentId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
            log.info("GET /api/documents/student/{documentId}",studentId);

            Pageable pageable = PageRequest.of(page, size);
            Page<DocumentResponse> response = documentService.getStudentDoc(studentId,pageable);

            return ResponseEntity.ok(ApiResponse.success("Document DELETE DONE",PageResponse.from(response)));
        }
    
}
