package com.brillian.signflow.repo;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.brillian.signflow.model.entities.Signature;

@Repository
public interface SignatureRepository extends JpaRepository<Signature, UUID>{

    List<Signature> findByRequestId(UUID requestId);
} 