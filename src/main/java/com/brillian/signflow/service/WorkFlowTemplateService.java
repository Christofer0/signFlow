package com.brillian.signflow.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.brillian.signflow.dto.request.create.CreateWorkflowTemplateRequest;
import com.brillian.signflow.dto.request.update.UpdateWorkflowTemplateRequest;
import com.brillian.signflow.dto.response.WorkflowTemplateResponse;
import com.brillian.signflow.exception.AlreadyExistsException;
import com.brillian.signflow.exception.ResourceNotFoundException;
import com.brillian.signflow.model.entities.WorkflowTemplate;
import com.brillian.signflow.repo.WorkflowTemplateRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@SuppressWarnings("null")
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkFlowTemplateService {

    private final WorkflowTemplateRepository workflowTemplateRepository;

    @Transactional
    public WorkflowTemplateResponse createWorkflowTemplate(CreateWorkflowTemplateRequest request){
        log.info("Registering new WorkFlow Template with code: {}", request.getCode());

        if(workflowTemplateRepository.existsByCode(request.getCode())){
            throw new AlreadyExistsException("WorkFlow Templates", "code", request.getCode());
        }
            
        WorkflowTemplate workflowTemplate = 
                WorkflowTemplate.builder()
            .code(request.getCode())
            .name(request.getName())
            .description(request.getDescription())
            .startLevel(request.getStartLevel())
            .minLevel(request.getMinLevel())
            .expiredDaysPerLevel(request.getExpiredDaysPerLevel())
            .autoEscalate(request.getAutoEscalate())
            .notifyBeforeExpiredHours(request.getNotifyBeforeExpiredHours())
            .build();

        workflowTemplateRepository.save(workflowTemplate);

        log.info("WorkFlow Template created succesfully {}", request.getCode());

        return mapToWorkflowTemplate(workflowTemplate);
            
    }

    @Transactional(readOnly = true)
    public List<WorkflowTemplateResponse> getAllWorkflowTemplate(){
        
        List<WorkflowTemplate> workflowTemplate = workflowTemplateRepository.findAll();
        
        return workflowTemplate.stream()
                .map(this::mapToWorkflowTemplate)
                .toList();

    }

    @Transactional(readOnly = true)
    public WorkflowTemplateResponse getWorkflowTemplateById(UUID workflowTemplateId) {
        
        WorkflowTemplate workflowTemplate = workflowTemplateRepository.findById(workflowTemplateId)
            .orElseThrow(() -> new ResourceNotFoundException("WorkflowTemplate","WorkflowTemplateId",workflowTemplateId));

        return mapToWorkflowTemplate(workflowTemplate);

    }

    @Transactional
    public WorkflowTemplateResponse updateWorkflowTemplate(UUID workflowTemplateId, UpdateWorkflowTemplateRequest request){

        WorkflowTemplate workflowTemplate = workflowTemplateRepository.findById(workflowTemplateId)
            .orElseThrow(() -> new ResourceNotFoundException("WorkflowTemplate","WorkflowTemplateId",workflowTemplateId));

        if(request.getName() != null){
            workflowTemplate.setName(request.getName());
        }
        if(request.getDescription() != null){
            workflowTemplate.setDescription(request.getDescription());
        }
        if(request.getStartLevel() != null){
            workflowTemplate.setStartLevel(request.getStartLevel());
        }
        if(request.getMinLevel() != null){
            workflowTemplate.setMinLevel(request.getMinLevel());
        }
        if(request.getExpiredDaysPerLevel() != null){
            workflowTemplate.setExpiredDaysPerLevel(request.getExpiredDaysPerLevel());
        }
        if(request.getAutoEscalate() != null){
            workflowTemplate.setAutoEscalate(request.getAutoEscalate());
        }
        if(request.getNotifyBeforeExpiredHours() != null){
            workflowTemplate.setNotifyBeforeExpiredHours(request.getNotifyBeforeExpiredHours());
        }

        WorkflowTemplate updateWorkflowTemplate = workflowTemplateRepository.save(workflowTemplate);

        log.info("update workflow Template ", updateWorkflowTemplate);

        return mapToWorkflowTemplate(updateWorkflowTemplate);

    }

    @Transactional
    public WorkflowTemplateResponse softDeleteWorkflowDTemplate(UUID workflowTemplateId){
        log.info("SOFT DELETE for workflow Template {}", workflowTemplateId);

        WorkflowTemplate workflowTemplate = workflowTemplateRepository.findById(workflowTemplateId)
            .orElseThrow(() -> new ResourceNotFoundException("Workflow Template", "id", workflowTemplateId.toString()));

        workflowTemplate.setIsActive(false);
        
        workflowTemplateRepository.save(workflowTemplate);

        return mapToWorkflowTemplate(workflowTemplate);
    }


    private WorkflowTemplateResponse mapToWorkflowTemplate(WorkflowTemplate workflowTemplate){
        return WorkflowTemplateResponse.builder()
        .code(workflowTemplate.getCode())
        .name(workflowTemplate.getName())
        .description(workflowTemplate.getDescription())
        .startLevel(workflowTemplate.getStartLevel())
        .minLevel(workflowTemplate.getMinLevel())
        .expiredDaysPerLevel(workflowTemplate.getExpiredDaysPerLevel())
        .autoEscalate(workflowTemplate.getAutoEscalate())
        .notifyBeforeExpiredHours(workflowTemplate.getNotifyBeforeExpiredHours())
        .isActive(workflowTemplate.getIsActive())
        .createdAt(workflowTemplate.getCreatedAt())
        .updatedAt(workflowTemplate.getUpdatedAt())
        .build();
    }
}
