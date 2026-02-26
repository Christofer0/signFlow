package com.brillian.signflow.repo;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.brillian.signflow.model.entities.WorkflowTemplate;

@Repository
public interface WorkflowTemplateRepository extends JpaRepository<WorkflowTemplate,UUID>{

    // Check if code exists
    boolean existsByCode(String code);
    
}
