package com.brillian.signflow.controller;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders; // ✅ BUKAN java.net.http
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.brillian.signflow.exception.ResourceNotFoundException;
import com.brillian.signflow.model.entities.Request;
import com.brillian.signflow.model.entities.Signature;
import com.brillian.signflow.model.entities.SignedDocument;
import com.brillian.signflow.repo.SignatureRepository;
import com.brillian.signflow.repo.SignedDocumentRepository;
import com.brillian.signflow.dto.response.VerificationResponse;
import com.brillian.signflow.dto.response.SignedDocumentResponse;
import com.brillian.signflow.security.UserPrincipal;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
@Slf4j
public class SignedDocumentController {

    private final SignedDocumentRepository signedDocumentRepository;
    private final SignatureRepository signatureRepository;

    @Value("${file.upload.dir}")
    private String uploadDir;

    /**
     * Download signed PDF dokumen.
     * Accessible: Student (own), Lecturer (involved), Admin
     */
    @GetMapping("/download/{requestId}")
    @PreAuthorize
    ("hasAnyRole('STUDENT', 'LECTURER', 'ADMIN')")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable UUID requestId,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        SignedDocument doc = signedDocumentRepository.findByRequestId(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Dokumen belum tersedia"));

        try {
            Path filePath = Paths.get(uploadDir).resolve(
                    doc.getFilePath().replace("uploads/", "")).normalize();

            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists()) {
                throw new ResourceNotFoundException("File tidak ditemukan");
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"surat-" + requestId + ".pdf\"")
                    .body(resource);

        } catch (Exception e) {
            log.error("Error downloading document", e);
            throw new RuntimeException("Gagal mengunduh dokumen");
        }
    }

    /**
     * Verifikasi keaslian dokumen via token (PUBLIC — tidak perlu login).
     * Diakses via QR Code atau link.
     */
    @GetMapping("/verify/{token}")
    public ResponseEntity<VerificationResponse> verifyDocument(@PathVariable String token) {

        Optional<SignedDocument> docOpt = signedDocumentRepository.findByVerificationToken(token);

        if (docOpt.isEmpty()) {
            return ResponseEntity.ok(VerificationResponse.builder()
                    .valid(false)
                    .message("Dokumen tidak ditemukan atau token tidak valid.")
                    .build());
        }

        SignedDocument doc = docOpt.get();
        Request request = doc.getRequest();

        // Ambil semua signatures
        List<Signature> signatures = signatureRepository.findByRequestId(request.getId());
        List<VerificationResponse.SignerInfo> signers = signatures.stream()
                .sorted(Comparator.comparingInt(Signature::getLevel).reversed())
                .map(sig -> VerificationResponse.SignerInfo.builder()
                        .lecturerName(sig.getLecturer().getName())
                        .level(sig.getLevel())
                        .signedAt(sig.getSignedAt())
                        .build())
                .toList();

        return ResponseEntity.ok(VerificationResponse.builder()
                .valid(true)
                .message("Dokumen ini asli dan telah disetujui secara digital.")
                .requestId(request.getId())
                .studentName(request.getStudent().getName())
                .requestType(request.getRequestType().getName())
                .approvedAt(request.getCompletedAt())
                .signers(signers)
                .build());
    }

    /**
     * Cek apakah signed document sudah tersedia untuk suatu request.
     */
    @GetMapping("/status/{requestId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'LECTURER', 'ADMIN')")
    public ResponseEntity<SignedDocumentResponse> getDocumentStatus(
            @PathVariable UUID requestId) {

        return signedDocumentRepository.findByRequestId(requestId)
                .map(doc -> ResponseEntity.ok(SignedDocumentResponse.builder()
                        .id(doc.getId())
                        .requestId(requestId)
                        .downloadUrl("/api/v1/documents/download/" + requestId)
                        .verificationToken(doc.getVerificationToken())
                        .verificationUrl("/api/v1/documents/verify/" + doc.getVerificationToken())
                        .generatedAt(doc.getGeneratedAt())
                        .build()))
                .orElse(ResponseEntity.notFound().build());
    }
}
