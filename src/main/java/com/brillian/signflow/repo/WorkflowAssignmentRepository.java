package com.brillian.signflow.repo;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.brillian.signflow.model.entities.WorkflowLevelAssignment;

@Repository
public interface WorkflowAssignmentRepository extends JpaRepository<WorkflowLevelAssignment,UUID> {
    
    @Query("SELECT wla FROM WorkflowLevelAssignment wla " +
        " WHERE wla.workflowTemplate.id = :workflowTemplateId " +
        " AND wla.level = :level " +
        " AND wla.studyProgram.id = :studyProgramId ")
        Optional<WorkflowLevelAssignment> findByWorkflowTemplateAndStudyProgram(
            @Param("workflowTemplateId") UUID workflowTemplateId,
            @Param("level") Integer level,
            @Param("studyProgramId")UUID studyProgramId
        );

   
    

} 

