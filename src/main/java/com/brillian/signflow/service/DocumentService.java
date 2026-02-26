package com.brillian.signflow.service;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;


import com.brillian.signflow.dto.request.create.CreateDocumentRequest;
import com.brillian.signflow.dto.response.DocumentResponse;
import com.brillian.signflow.exception.ResourceNotFoundException;
import com.brillian.signflow.mapper.DocumentMapper;
import com.brillian.signflow.model.entities.Document;
import com.brillian.signflow.model.entities.Student;
import com.brillian.signflow.repo.DocumentRepository;
import com.brillian.signflow.repo.StudentRepository;
import com.brillian.signflow.security.UserPrincipal;
import com.brillian.signflow.util.FileUtils;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@SuppressWarnings("null")
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {
    private final DocumentRepository documentRepository;
    private final StudentRepository studentRepository;
    private final DocumentMapper documentMapper;

    @Value("${file.upload.dir}")
    private String uploadDir;

    @Value("${file.max.size}")
    private String maxSizeConfig;

    @Value("${file.allowed.types}")
    private String allowedTypesConfig;

    @Transactional
    public DocumentResponse createDocument(CreateDocumentRequest request,MultipartFile file,String nomorInduk) {
        log.info("Uploading document: {} by student: {}", request.getTitle(), nomorInduk);
        
        // validate file
        if(file == null || file.isEmpty()) {
            throw new RuntimeException("File is required");
        }

        // validate file size 
        long maxSizeBytes = FileUtils.parseSizeToBytes(maxSizeConfig);
        if(file.getSize() > maxSizeBytes){
            throw new RuntimeException("File size max 10MB");
        }

        Student student = studentRepository.findByUserNomorInduk(nomorInduk)
            .orElseThrow(() -> new ResourceNotFoundException("Student Not Found"));
        
        // Validate extention
        String originalName = file.getOriginalFilename();
        String extension = FileUtils.getExtension(originalName);

        List<String> allowedExtensions =
                Arrays.stream(allowedTypesConfig.split(","))
                        .map(String::trim)
                        .toList();

        if (!allowedExtensions.contains(extension.toLowerCase())) {
            throw new RuntimeException("File type not allowed: " + extension);
        }

        try {
            // 4️⃣ Create directory if not exists
            Path uploadPath = Paths.get(uploadDir , "documents");
            Files.createDirectories(uploadPath);

            // 5️⃣ Generate unique filename
            String timestamp = String.valueOf(System.currentTimeMillis());
            String storedName = nomorInduk + "_" + timestamp + "_" + originalName;

            Path filePath = uploadPath.resolve(storedName);

            // 6️⃣ Save file to disk
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // 7️⃣ Save metadata to DB
            Document document = Document.builder()
                    .student(student)
                    .title(request.getTitle())
                    .filePath(filePath.toString())
                    .fileSize(file.getSize())
                    .mimeType(file.getContentType())
                    .version(1)
                    .build();

            documentRepository.save(document);

            // 8️⃣ Return response
            return DocumentResponse.builder()
                    .id(document.getId())
                    .title(document.getTitle())
                    .fileName(originalName)
                    .fileSize(document.getFileSize())
                    .mimeType(document.getMimeType())
                    .version(document.getVersion())
                    .createdAt(document.getCreatedAt())
                    .build();

        } catch (IOException e) {
            throw new RuntimeException("Failed to store file", e);
        }
    }

    @Transactional(readOnly = true)
    public Page<DocumentResponse> getDocumentByMe(String nomorInduk, Pageable pageable){

        Student student = studentRepository
                .findByUserNomorInduk(nomorInduk)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        return documentRepository
                .findByStudentId(student.getId(), pageable)
                .map(documentMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<DocumentResponse> getDocumentByStudentId(UUID studentId,Pageable pageable){

        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("studentId not Found"));
            
        
        return documentRepository
                .findByStudentId(student.getId(), pageable)
                .map(documentMapper::toResponse);
    }

    @Transactional
    public ResponseEntity<Resource> downloadDocument(UUID documentId, UserPrincipal currentUser){

        log.info("Start proces Download Document");

        Document doc = documentRepository.findById(documentId)
            .orElseThrow(() -> new ResourceNotFoundException("Document Not Found Bro"));

        // cek benar pemilik tidak
        if (currentUser.getAuthorities().stream()
        .anyMatch(a -> "ROLE_STUDENT".equals(a.getAuthority()))) {

            if (!doc.getStudent().getUser().getId().equals(currentUser.getId())) {
                throw new AccessDeniedException("Document bukan milik kamu");
            }
        }
        
        try {
            Path path = Paths.get(doc.getFilePath());
            Resource resource = new UrlResource(path.toUri());

            if (!resource.exists()) {
                throw new ResourceNotFoundException("File tidak ditemukan");
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + doc.getTitle() + "\"")
                    .body(resource);

        } catch (Exception e) {
            throw new RuntimeException("Gagal download file", e);
        }
    }

    @Transactional
    public DocumentResponse deleteDocument(UUID documentId, UserPrincipal currentUser) {
        log.info("HARD DELETE for Document {}", documentId);

        Document doc = documentRepository.findById(documentId)
            .orElseThrow(() -> new ResourceNotFoundException("Document Not Found Bro"));

        // cek benar pemilik tidak
        if (currentUser.getAuthorities().stream()
        .anyMatch(a -> "ROLE_STUDENT".equals(a.getAuthority()))) {

            if (!doc.getStudent().getUser().getId().equals(currentUser.getId())) {
                throw new AccessDeniedException("Document bukan milik kamu");
            }
        }
        
        try{
            Path path = Paths.get(doc.getFilePath());
            Files.deleteIfExists(path);
        } catch(IOException e) {
            throw new RuntimeException("Gagal download file", e);
        }

        //delete data di db
        documentRepository.delete(doc);

        return documentMapper.toResponse(doc);
        
    }

    public Page<DocumentResponse> getStudentDoc(UUID studentId, Pageable pageable){
        if(!studentRepository.existsById(studentId)){
            throw new ResourceNotFoundException("Document By Strudent not found");
        }

        Page<Document> doc = documentRepository.findByStudentId(studentId, pageable);
        
        if(doc.isEmpty()){
            throw new ResourceNotFoundException("Document By Strudent not found");
        }

        return doc.map(documentMapper::toResponse);

    }

}
