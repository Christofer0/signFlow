package com.brillian.signflow.model.entities;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// domain/entity/SignedDocument.java
@Entity
@Table(name = "signed_documents")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class SignedDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", nullable = false, unique = true)
    private Request request;

    @Column(name = "file_path", nullable = false)
    private String filePath; // uploads/signed-documents/uuid.pdf

    @Column(name = "verification_token", unique = true, nullable = false, length = 64)
    private String verificationToken; // token unik untuk verifikasi

    @Column(name = "document_hash", nullable = false, length = 64)
    private String documentHash; // SHA-256 hash dari file PDF

    @Column(name = "generated_at")
    private LocalDateTime generatedAt;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}