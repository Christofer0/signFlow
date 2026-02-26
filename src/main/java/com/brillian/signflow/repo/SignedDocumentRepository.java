package com.brillian.signflow.repo;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.brillian.signflow.model.entities.SignedDocument;

public interface SignedDocumentRepository extends JpaRepository<SignedDocument, UUID> {
    Optional<SignedDocument> findByRequestId(UUID requestId);
    Optional<SignedDocument> findByVerificationToken(String token);
}
