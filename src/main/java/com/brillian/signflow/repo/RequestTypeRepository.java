package com.brillian.signflow.repo;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.brillian.signflow.model.entities.RequestType;

@Repository
public interface RequestTypeRepository extends JpaRepository<RequestType,UUID>{
  boolean existsByCode(String code);  

     @Query("SELECT rt FROM RequestType rt " +
           "WHERE rt.id = :requestTypeId " +
           "AND rt.isActive = true")
   Optional<RequestType> findActiveById(
        @Param("requestTypeId") UUID requestTypeId
    );
} 
