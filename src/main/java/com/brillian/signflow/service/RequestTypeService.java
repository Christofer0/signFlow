package com.brillian.signflow.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.brillian.signflow.dto.request.create.CreateRequestTypeRequest;
import com.brillian.signflow.dto.request.update.UpdateRequestTypeRequest;
import com.brillian.signflow.dto.response.RequestTypeResponse;
import com.brillian.signflow.dto.response.WorkflowTemplateSimpleResponse;
import com.brillian.signflow.exception.AlreadyExistsException;
import com.brillian.signflow.exception.ResourceNotFoundException;
import com.brillian.signflow.model.entities.RequestType;
import com.brillian.signflow.model.entities.WorkflowTemplate;
import com.brillian.signflow.repo.RequestTypeRepository;
import com.brillian.signflow.repo.WorkflowTemplateRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@SuppressWarnings("null")
@Slf4j
@Service
@RequiredArgsConstructor
public class RequestTypeService {
    
    private final RequestTypeRepository requestTypeRepository;
    private final WorkflowTemplateRepository workflowTemplateRepository;
    
    @Transactional
    public RequestTypeResponse createRequestType(CreateRequestTypeRequest request){
        log.info("created for ReqType {}");

        if(requestTypeRepository.existsByCode(request.getCode())){
            throw new AlreadyExistsException("RequestType", "code", request.getCode());
        }
        WorkflowTemplate workflowTemplate = workflowTemplateRepository.findById(request.getWorkflowTemplateId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "WorkflowTemplate", "id", request.getWorkflowTemplateId()));

        RequestType requestType = RequestType.builder()
                            .code(request.getCode()) 
                            .name(request.getName())
                            .description(request.getDescription())
                            .workflowTemplate(workflowTemplate)
                            .requiresDocument(true)
                            .isActive(true)
                            .build();

        RequestType saved = requestTypeRepository.save(requestType);

        return mapToRequestTypeResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<RequestTypeResponse> getAllRequestTypes(){
        
        List<RequestType> requestTypes = requestTypeRepository.findAll();

        return requestTypes.stream()
            .map(this:: mapToRequestTypeResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public RequestTypeResponse getRequestTypeById(UUID requestTypeById) {
        RequestType requestType = requestTypeRepository.findById(requestTypeById)
            .orElseThrow(() -> new ResourceNotFoundException("RequestType","id",requestTypeById));

        return mapToRequestTypeResponse(requestType);
    }

    @Transactional
    public RequestTypeResponse updateRequestType(
        UUID requestTypeId, UpdateRequestTypeRequest request){
        
        RequestType requestType = requestTypeRepository.findById(requestTypeId)
            .orElseThrow(() -> new ResourceNotFoundException("requestTypeId","requestType Id", requestTypeId));

        if(request.getName() != null) {
            requestType.setName(request.getName());
        }
        if(request.getDescription() != null){
            requestType.setDescription(request.getDescription());
        }
        if(request.getWorkflowTemplateId() != null) {
            WorkflowTemplate workflowTemplate = workflowTemplateRepository.findById(request.getWorkflowTemplateId())
                .orElseThrow(() -> new ResourceNotFoundException("workFlowTemplateId"));

            requestType.setWorkflowTemplate(workflowTemplate);
        }
        if(request.getRequiresDocument() != null){
            requestType.setRequiresDocument(request.getRequiresDocument());        
        }

        RequestType updated = 
            requestTypeRepository.save(requestType);

        return mapToRequestTypeResponse(updated);
    }

    @Transactional
        public RequestTypeResponse softDelete(UUID requestTypeById) {
                
                log.info("SOFT DELETE for requestTypeById {}", requestTypeById);

                RequestType requestType = requestTypeRepository.findById(requestTypeById)
                        .orElseThrow(() -> new ResourceNotFoundException("requestTypeById", "id", requestTypeById));

                requestType.setIsActive(false);
                return mapToRequestTypeResponse(requestType);
        }

    private RequestTypeResponse mapToRequestTypeResponse(
        RequestType assignment) {

            return RequestTypeResponse.builder()
                .id(assignment.getId())
                .code(assignment.getCode())
                .name(assignment.getName())
                .description(assignment.getDescription())
                .requiresDocument(assignment.getRequiresDocument())
                .isActive(assignment.getIsActive())
                .createdAt(assignment.getCreatedAt())
                .workflowTemplate(
                    WorkflowTemplateSimpleResponse.builder()
                        .id(assignment.getWorkflowTemplate().getId())
                        .name(assignment.getWorkflowTemplate().getName())
                        .build()
                )
                .build();        
        }

}
