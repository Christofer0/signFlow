package com.brillian.signflow.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.brillian.signflow.dto.request.RejectRequestRequest;
import com.brillian.signflow.dto.request.create.CreateRequestRequest;
import com.brillian.signflow.dto.request.requestRequest.ApproveRequestRequest;
import com.brillian.signflow.dto.request.requestRequest.EscalationRequest;
import com.brillian.signflow.dto.request.requestRequest.ReassignRequest;
import com.brillian.signflow.dto.response.NotificationResponse;
import com.brillian.signflow.dto.response.RequestLogResponse;
import com.brillian.signflow.dto.response.requestResponse.RequestDetailResponse;
import com.brillian.signflow.dto.response.requestResponse.RequestResponse;
import com.brillian.signflow.dto.response.requestResponse.StatisticResponse;
import com.brillian.signflow.exception.BadRequestException;
import com.brillian.signflow.exception.ResourceNotFoundException;
import com.brillian.signflow.mapper.RequestMapper;
import com.brillian.signflow.mapper.StatisticMapper;
import com.brillian.signflow.model.entities.Document;
import com.brillian.signflow.model.entities.Lecturer;
import com.brillian.signflow.model.entities.LecturerStudyProgram;
import com.brillian.signflow.model.entities.Request;
import com.brillian.signflow.model.entities.RequestLog;
import com.brillian.signflow.model.entities.RequestType;
import com.brillian.signflow.model.entities.Signature;
import com.brillian.signflow.model.entities.Student;
import com.brillian.signflow.model.entities.WorkflowLevelAssignment;
import com.brillian.signflow.model.entities.WorkflowTemplate;
import com.brillian.signflow.model.enums.LogAction;
import com.brillian.signflow.model.enums.RequestStatus;
import com.brillian.signflow.repo.DocumentRepository;
import com.brillian.signflow.repo.LecturerRepository;
import com.brillian.signflow.repo.LecturerStudyProgramRepository;
import com.brillian.signflow.repo.RequestLogRepository;
import com.brillian.signflow.repo.RequestRepository;
import com.brillian.signflow.repo.RequestTypeRepository;
import com.brillian.signflow.repo.SignatureRepository;
import com.brillian.signflow.repo.SignedDocumentRepository;
import com.brillian.signflow.repo.StudentRepository;
import com.brillian.signflow.repo.WorkflowAssignmentRepository;
import com.brillian.signflow.repo.WorkflowTemplateRepository;
import com.brillian.signflow.security.UserPrincipal;
import com.brillian.signflow.service.signature.PdfSignatureService;
import com.brillian.signflow.service.signature.SignatureHashService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RequestService {
    private final RequestRepository requestRepository;
    private final StudentRepository studentRepository;
    private final RequestTypeRepository requestTypeRepository;
    private final DocumentRepository documentRepository;
    private final WorkflowTemplateRepository workflowTemplateRepository;
    private final WorkflowAssignmentRepository workflowAssignmentRepository;
    private final LecturerRepository lecturerRepository;
    private final SignatureRepository signatureRepository;
    private final NotificationService notificationService;
    private final RequestLogRepository requestLogRepository;
    private final LecturerStudyProgramRepository lecturerStudyProgramRepository;
    private final RequestMapper requestMapper;
    private final StatisticMapper statisticMapper;
    private final EmailService emailService;
    private final PdfSignatureService pdfSignatureService;
    private final SignatureHashService signatureHashService;
    private final SignedDocumentRepository signedDocumentRepository;


    @Transactional
    public RequestResponse createRequest(CreateRequestRequest request, UserPrincipal currentUser){
        log.info("created req started documentId:{} by requestType {}",request.getDocumentId(),request.getRequestTypeId());

        UUID requestTypeId = Objects.requireNonNull(
            request.getRequestTypeId(), "requestTypeId tidak boleh null"
        );
        UUID documentId = request.getDocumentId();

        Student student = studentRepository.findActiveByUserId(currentUser.getId())
            .orElseThrow(() -> new ResourceNotFoundException("mahasiswa tidak ada"));

        RequestType requestType = requestTypeRepository.findActiveById(requestTypeId)
            .orElseThrow(() -> new ResourceNotFoundException("RequestType tidak ada"));

        Document doc = Optional.ofNullable(documentId)
            .map(id -> documentRepository.findById(
                    Objects.requireNonNull(id, "documentId tidak boleh null")
                )
                .orElseThrow(() -> new ResourceNotFoundException("Document tidak ditemukan"))
            )
            .orElse(null);
        
        UUID workflowTemplateId = Objects.requireNonNull(
            Objects.requireNonNull(
                requestType.getWorkflowTemplate(),
                "Workflow template belum diset"
            ).getId(),
            "Workflow template ID tidak boleh null"
        );

        WorkflowTemplate workflowTemplate = workflowTemplateRepository
            .findById(workflowTemplateId)
            .orElseThrow(() -> new ResourceNotFoundException("Workflow Template tidak ada"));
        
        if(student.getStudyProgram() == null){
            throw new IllegalStateException("Mahasiswa belum punya program study");
        }
        
        WorkflowLevelAssignment workflowLevelAssignment = workflowAssignmentRepository
                .findByWorkflowTemplateAndStudyProgram(workflowTemplate.getId(),workflowTemplate.getStartLevel(),student.getStudyProgram().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Workflow Assignment tidak ada"));
        
        if(workflowLevelAssignment.getLecturer() == null){
            throw new IllegalStateException("Dosen penanggung jawab belum diset");
        }

        UUID lecturerId = Objects.requireNonNull(
            workflowLevelAssignment.getLecturer().getId(), "lecturerId tidak boleh null"
        );
        
        Lecturer lecturer = lecturerRepository.findById(lecturerId)
            .orElseThrow(() -> new ResourceNotFoundException("Workflow Assignment tidak ada"));

        if(requestType.getRequiresDocument()){
            if(doc == null){
                throw new BadRequestException("Request ini membutuhkan document");
            }
            if(!doc.getStudent().getId().equals(student.getId())){
                throw new RuntimeException("Anda bukan permilik document ini");
            }
        }
        else if(!requestType.getRequiresDocument()){
            if(doc != null){
                throw new RuntimeException("Request ini tidak membutuhkan document");
            }
        }
        
        Request req = Request.builder()
                .student(student)
                .requestType(requestType)
                .document(doc)
                .currentLevel(workflowTemplate.getStartLevel())
                .status(RequestStatus.PENDING)
                .currentLecturer(workflowLevelAssignment.getLecturer())
                .build();

        Request savedRequest = Objects.requireNonNull(
            requestRepository.save(req),
            "Request gagal disimpan"
        );

        NotificationResponse response = notificationService.createNotificationForLecturer(savedRequest, lecturer, LogAction.SUBMITTED);

        log.info("Request created & notification sent",response);

        log.info(
        "Create request by studentId={}, requestTypeId={}, documentId={}",
        student.getId(),
        requestTypeId,
        documentId
        );

        return requestMapper.ToResponse(savedRequest);
        

    }

    @Transactional
    public Page<RequestResponse> getMyRequest(UserPrincipal currentUser, Pageable pageable){

        log.info("lets get my documents!!");

        Student student = studentRepository.findByUserId(currentUser.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Student tidak ditemukan"));

        return requestRepository.findByStudentId(student.getId(), pageable)
            .map(requestMapper::ToResponse);

    }

    @Transactional(readOnly = true)
    public RequestDetailResponse getRequestDetail(UUID requestId, UserPrincipal currentUser){
        log.info("GET Request detail by Id");

        requestId = Objects.requireNonNull(
            requestId, "requestI d tidak boleh null"
        );

        Request reqExists = requestRepository.findById(requestId)
            .orElseThrow(() -> new ResourceNotFoundException("request tidak ditemukan"));

        Document doc = reqExists.getDocument();
        if (doc != null) {
            if (currentUser.getAuthorities().stream()
                .anyMatch(a -> "ROLE_STUDENT".equals(a.getAuthority()))) {

                if (!doc.getStudent().getUser().getId().equals(currentUser.getId())) {
                    throw new AccessDeniedException("Document bukan milik kamu");
                }
            }
        }

        if (currentUser.getAuthorities().stream()
            .anyMatch(a -> "ROLE_LECTURER".equals(a.getAuthority()))) {

            if (!reqExists.getCurrentLecturer().getUser().getId()
                    .equals(currentUser.getId())) {
                throw new AccessDeniedException("Anda bukan penanggung jawab dokumen ini");
            }
        }

        List<RequestLog> logs =
            requestLogRepository.findByRequestId(reqExists.getId());

        return requestMapper.ToDetailResponse(reqExists,logs);
    }

    @Transactional(readOnly = true)
    public List<RequestLogResponse> getLogsByRequestId(UUID requestId, UserPrincipal currentUser){
        log.info("GET Request detail by Id");

        requestId = Objects.requireNonNull(
            requestId, "requestTypeId tidak boleh null"
        );

        Request reqExists = requestRepository.findById(requestId)
            .orElseThrow(() -> new ResourceNotFoundException("request tidak ditemukan"));
        
        Document doc = reqExists.getDocument();
        
        if (doc != null) {
            if (currentUser.getAuthorities().stream()
                .anyMatch(a -> "ROLE_STUDENT".equals(a.getAuthority()))) {

                if (!doc.getStudent().getUser().getId().equals(currentUser.getId())) {
                    throw new AccessDeniedException("Document bukan milik kamu");
                }
            }
        }
        
        if (currentUser.getAuthorities().stream()
            .anyMatch(a -> "ROLE_LECTURER".equals(a.getAuthority()))) {

            if (!reqExists.getCurrentLecturer().getUser().getId()
                    .equals(currentUser.getId())) {
                throw new AccessDeniedException("Anda bukan penanggung jawab dokumen ini");
            }
        }

        List<RequestLog> logs = requestLogRepository.findByRequestIdOrderByActionTimeAsc(reqExists.getId());

        return requestMapper.mapRequestLog(logs);

    }

    @Transactional
    public RequestDetailResponse approvRequest(
            UUID requestId,
            ApproveRequestRequest req,
            UserPrincipal currentUser) {

        log.info("Approve Request");

        // 🔹 1. Get Request
        Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request tidak ada"));

        if (request.getStatus() != RequestStatus.PENDING &&
            request.getStatus() != RequestStatus.IN_PROGRESS) {
            throw new BadRequestException("Request sudah selesai");
        }

        // 🔹 2. Get Lecturer
        Lecturer lecturer = lecturerRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Dosen tidak ada"));

        if (!lecturer.getId().equals(request.getCurrentLecturer().getId())) {
            throw new BadRequestException("Anda tidak punya hak akses atas request ini");
        }

        // 🔹 3. Time & Duration (FIXED)
        LocalDateTime now = LocalDateTime.now();
        long responseDurationMinutes = Duration
                .between(request.getLastActionAt(), now)
                .toMinutes();

        // 🔹 4. Get Workflow Data
        RequestType requestType = requestTypeRepository
                .findById(request.getRequestType().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Request Type tidak ada"));

        WorkflowTemplate workflowTemplate = workflowTemplateRepository
                .findById(requestType.getWorkflowTemplate().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Workflow template tidak ada"));

        Integer currentLevel = request.getCurrentLevel();
        Integer minLevel = workflowTemplate.getMinLevel();

        boolean isFinal = currentLevel.equals(minLevel);
        Integer nextLevel = currentLevel - 1;

        // 🔹 5. Create Signature (UPDATE)
        Signature signature = Signature.builder()
                .request(request)
                .lecturer(lecturer)
                .level(currentLevel)
                .signedAt(now)
                .signatureHash(
                    signatureHashService.generateSignatureHash(
                        request.getId(), lecturer.getId(), currentLevel, now))
                .build();

        signatureRepository.save(signature);

        // 🔀 CASE 1: FINAL APPROVAL (UPDATE)
        if (isFinal) {
            request.setStatus(RequestStatus.APPROVED);
            request.setCompletedAt(now);
            request.setCurrentLecturer(null);
            request.setLastActionAt(now);
            requestRepository.save(request);

            // 🔐 Generate Signed PDF
            try {
                List<Signature> allSignatures = signatureRepository.findByRequestId(request.getId());
                pdfSignatureService.generateSignedDocument(request, allSignatures);
                log.info("Signed PDF generated for request: {}", request.getId());
            } catch (Exception e) {
                log.error("Failed to generate signed PDF for request: {}", request.getId(), e);
                // Non-fatal: jangan rollback approval hanya karena PDF gagal
            }

            RequestLog requestLog = RequestLog.builder()
                    .request(request)
                    .fromLevel(currentLevel)
                    .toLevel(currentLevel)
                    .lecturer(lecturer)
                    .action(LogAction.APPROVED)
                    .responseDurationMinutes((int) responseDurationMinutes)
                    .build();
            requestLogRepository.save(requestLog);

            sendEmailIfExists(request);
            notificationService.createNotificationForStudent(request, request.getStudent(), LogAction.APPROVED, null);

            List<RequestLog> logs = requestLogRepository.findByRequestId(request.getId());
            return requestMapper.ToDetailResponse(request, logs);
        }

        // 🔀 =========================
        // 🔀 CASE 2: ESCALATION
        // 🔀 =========================

        WorkflowLevelAssignment workflowLevelAssignment =
                workflowAssignmentRepository.findByWorkflowTemplateAndStudyProgram(
                        workflowTemplate.getId(),
                        nextLevel,
                        request.getStudent().getStudyProgram().getId()
                ).orElseThrow(() -> new ResourceNotFoundException("Next lecturer tidak ditemukan"));

        Lecturer nextLecturer = workflowLevelAssignment.getLecturer();

        // 🔹 Update Request
        request.setCurrentLevel(nextLevel);
        request.setCurrentLecturer(nextLecturer);
        request.setStatus(RequestStatus.IN_PROGRESS);
        request.setLastActionAt(now);

        // 🔹 Log
        RequestLog requestLog = RequestLog.builder()
                .request(request)
                .fromLevel(currentLevel)
                .toLevel(nextLevel)
                .lecturer(lecturer)
                .action(LogAction.APPROVED)
                .responseDurationMinutes((int) responseDurationMinutes)
                .build();

        requestLogRepository.save(requestLog);
        requestRepository.save(request);

        // 🔔 TODO: Notify Next Lecturer
        NotificationResponse response = notificationService.createNotificationForLecturer(request, nextLecturer, LogAction.APPROVED);
        
        List<RequestLog> logs = requestLogRepository.findByRequestId(request.getId());

        return requestMapper.ToDetailResponse(request, logs);
    }

    @Transactional
    public RequestDetailResponse rejectRequest(
        UUID requestId,
        RejectRequestRequest req,
        UserPrincipal currentUser) {
            log.info("Reject Request");

            // getRequest
            Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request Tidak ada"));

            if(request.getStatus() != RequestStatus.PENDING &&
               request.getStatus() != RequestStatus.IN_PROGRESS) {
                throw new BadRequestException("Request sudah selesai");
            }

            Integer currentLevel = request.getCurrentLevel();

            // getLecturer
            Lecturer lecturer = lecturerRepository.findByUserId(currentUser.getId())
               .orElseThrow(() -> new ResourceNotFoundException("Dosen Tidak DItemukan"));
            
            if(!lecturer.getId().equals(request.getCurrentLecturer().getId())){
                throw new BadRequestException("Anda tidak memiliki akses atas request ini");
            }

            if(req.getRejectionReason() == null){
                throw new ResourceNotFoundException("berikan alasan penolakan");
            }

            LocalDateTime now = LocalDateTime.now();
            long responseDurationMinutes = Duration
                    .between(request.getLastActionAt(), now)
                    .toMinutes();

            LecturerStudyProgram lecturerStudyProgram = lecturerStudyProgramRepository.findByLecturerId(lecturer.getId());
            String jabatan = lecturerStudyProgram.getPositionName();

            request.setStatus(RequestStatus.REJECTED);
            request.setRejectionReason(req.getRejectionReason());
            request.setCompletedAt(now);
            request.setCurrentLecturer(null);
            request.setLastActionAt(now);

            RequestLog requestLog = RequestLog.builder()
                    .request(request)
                    .fromLevel(currentLevel)
                    .lecturer(lecturer)
                    .action(LogAction.REJECTED)
                    .note(jabatan)
                    .responseDurationMinutes((int) responseDurationMinutes)
                    .build();

            RequestLog logResponse = requestLogRepository.save(requestLog);
            requestRepository.save(request);

            // 🔥 EMAIL (SAFE + ASYNC)
            sendEmailIfExists(request);

            // Notif
            NotificationResponse lecturerNotif = notificationService.createNotificationForLecturer(request, lecturer, LogAction.REJECTED);
            NotificationResponse studentNotif = notificationService.createNotificationForStudent(request, request.getStudent(),LogAction.REJECTED, req.getRejectionReason());
            
            List<RequestLog> logs = requestLogRepository.findByRequestId(request.getId());

            return requestMapper.ToDetailResponse(request,logs);

    }

    @Transactional(readOnly = true)
    public Page<RequestResponse> getPendingRequestByMe(
            UserPrincipal currentUser,
            Pageable pageable
    ) {

        log.info("Get pending & in progress requests by lecturer {}", currentUser.getId());

        Lecturer lecturer = lecturerRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Dosen Tidak Ditemukan"));

        // ✅ HARD CODE STATUS
        List<RequestStatus> statuses = List.of(
                RequestStatus.PENDING,
                RequestStatus.IN_PROGRESS
        );

        Page<Request> pageResult =
                requestRepository.findByCurrentLecturerIdAndStatusIn(
                        lecturer.getId(),
                        statuses,
                        pageable
                );

        return pageResult.map(requestMapper::ToResponse);
    }

    @Transactional(readOnly = true)
    public Page<RequestResponse> getHistoryRequestByMe(
            UserPrincipal currentUser,
            RequestStatus status,
            Pageable pageable
    ) {
        log.info("status {}",status);
        log.info("lecturer id {}", currentUser.getId());
        Lecturer lecturer = lecturerRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Dosen Tidak Ditemukan"));
        
        List<LogAction> statuses = List.of(
                LogAction.APPROVED,
                LogAction.REJECTED
        );
        UUID lecturerId = lecturer.getId();
        Page<Request> pageResult =
                requestRepository.findHistoryByLecturerAndStatus(
                        lecturerId,
                        status,
                        statuses,
                        pageable
                );

        return pageResult.map(requestMapper::ToHistoryResponse);
    }

    @Transactional(readOnly = true)
    public Page<RequestResponse> searchRequest(
            String keyword,
            RequestStatus status,
            Pageable pageable
    ) {
        Page<Request> pageResult =
                requestRepository.searchRequests(
                        keyword,
                        status,
                        pageable
                );
        return pageResult.map(requestMapper::ToHistoryResponse);
    }

    @Transactional(readOnly = true)
    public Page<RequestResponse> getAll(
            Pageable pageable
    ) {
        Page<Request> pageResult =
                requestRepository.findAll(
                        pageable
                );
        return pageResult.map(requestMapper::ToHistoryResponse);
    }
    
    @Transactional(readOnly = true)
    public StatisticResponse getMyStatistics(UserPrincipal currentUser) {

        String role = currentUser.getAuthorities()
                .iterator().next().getAuthority()
                .replace("ROLE_", "");

        if(!role.equals("STUDENT") && !role.equals("LECTURER")){
            throw new AccessDeniedException("Siapa kamu?");
        }

        StatisticResponse response = new StatisticResponse();

        if(role.equals("STUDENT")){
            Student student = studentRepository.findByUserId(currentUser.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Mahasiswa tidak ditemukan"));

            // 1. summary
            List<Object[]> stats = requestRepository.findStatisticStudent(student.getId());
            response.setSummary(statisticMapper.mapResult(stats));

            // 2. last 5 requests
            List<Request> recent = requestRepository
                    .findTop5ByStudentIdOrderByCreatedAtDesc(student.getId());
            response.setRecentRequests(statisticMapper.toResponseList(recent));

            // 3. avg approval time
            Double avg = requestRepository.findAvgApprovalDays(student.getId());
            response.setAvgApprovalDays(avg);
        }

        if(role.equals("LECTURER")){
            Lecturer lecturer = lecturerRepository.findByUserId(currentUser.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Lecturer tidak ditemukan"));

            // summary (basic dulu)
            List<Object[]> stats = requestRepository.findStatisticLecturer(lecturer.getId());
            response.setSummary(statisticMapper.mapResult(stats));

            // bisa tambah nanti:
            response.setRecentRequests(List.of());
            response.setAvgApprovalDays(null);
        }

        return response;
    }


    @Transactional
    public RequestDetailResponse escalateRequest(
            UUID requestId,
            EscalationRequest req,
            UserPrincipal currentUser) {

        log.info("Escalate Request {}", requestId);

        // 🔹 1. Get Request
        Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request tidak ada"));

        // 🔹 2. Validasi Status
        if (request.getStatus() != RequestStatus.PENDING &&
            request.getStatus() != RequestStatus.IN_PROGRESS) {
            throw new BadRequestException("Request tidak bisa di-escalate");
        }

        // 🔹 3. Validasi Level (tidak boleh di level tertinggi)
        Integer currentLevel = request.getCurrentLevel();

        RequestType requestType = requestTypeRepository
                .findById(request.getRequestType().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Request Type tidak ada"));

        WorkflowTemplate workflowTemplate = workflowTemplateRepository
                .findById(requestType.getWorkflowTemplate().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Workflow template tidak ada"));

        Integer minLevel = workflowTemplate.getMinLevel();

        if (currentLevel.equals(minLevel)) {
            throw new BadRequestException("Sudah di level tertinggi, tidak bisa escalate");
        }

        Integer nextLevel = currentLevel - 1;

        // 🔹 4. Cari Lecturer Tujuan
        Lecturer nextLecturer;

        if (req.getNewLecturerId() != null) {
            // 🔸 Manual reassign
            nextLecturer = lecturerRepository.findById(UUID.fromString(req.getNewLecturerId()))
                    .orElseThrow(() -> new ResourceNotFoundException("Lecturer tidak ditemukan"));
        } else {
            // 🔸 Ambil dari workflow
            WorkflowLevelAssignment workflowLevelAssignment =
                    workflowAssignmentRepository.findByWorkflowTemplateAndStudyProgram(
                            workflowTemplate.getId(),
                            nextLevel,
                            request.getStudent().getStudyProgram().getId()
                    ).orElseThrow(() -> new ResourceNotFoundException("Next lecturer tidak ditemukan"));

            nextLecturer = workflowLevelAssignment.getLecturer();
        }

        // 🔹 5. Get Admin (untuk log)
        Lecturer adminLecturer = lecturerRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Admin tidak ditemukan"));

        // 🔹 6. Time
        LocalDateTime now = LocalDateTime.now();

        long responseDurationMinutes = Duration
                .between(request.getLastActionAt(), now)
                .toMinutes();

        // 🔹 7. Update Request (CORE)
        request.setCurrentLevel(nextLevel);
        request.setCurrentLecturer(nextLecturer);
        request.setStatus(RequestStatus.ESCALATED);
        request.setLastActionAt(now);
        request.setExpiredAt(now.plusDays(3)); // ✅ WAJIB (reset SLA)

        // 🔹 8. Create Log
        RequestLog requestLog = RequestLog.builder()
                .request(request)
                .fromLevel(currentLevel)
                .toLevel(nextLevel)
                .lecturer(adminLecturer)
                .action(LogAction.ESCALATED)
                .note(req.getReason()) // ✅ simpan alasan
                .responseDurationMinutes((int) responseDurationMinutes)
                .build();

        requestLogRepository.save(requestLog);

        // 🔹 9. Save Request
        requestRepository.save(request);

        // 🔹 10. Get Logs
        List<RequestLog> logs = requestLogRepository.findByRequestId(request.getId());

        // 🔥 EMAIL (SAFE + ASYNC)
        sendEmailIfExists(request);

        return requestMapper.ToDetailResponse(request, logs);
    }
    
    @Transactional
    public RequestDetailResponse reassignRequest(
            UUID requestId,
            ReassignRequest req,
            UserPrincipal currentUser) {

        log.info("Reassign Request {}", requestId);

        // 🔹 1. Get Request
        Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request tidak ada"));

        // 🔹 2. Validasi Status
        if (request.getStatus() != RequestStatus.PENDING &&
            request.getStatus() != RequestStatus.IN_PROGRESS) {
            throw new BadRequestException("Request tidak bisa di-reassign");
        }

        // 🔹 3. Validasi Lecturer Baru
        if (req.getNewLecturerId() == null) {
            throw new BadRequestException("newLecturerId wajib diisi");
        }

        Lecturer newLecturer = lecturerRepository.findById(UUID.fromString(req.getNewLecturerId()))
                .orElseThrow(() -> new ResourceNotFoundException("Lecturer tidak ditemukan"));

        // 🔹 OPTIONAL VALIDATION (recommended)
        // cek lecturer masih aktif
        if (!newLecturer.getIsActive()) {
            throw new BadRequestException("Lecturer tidak aktif");
        }

        // 🔹 4. Simpan data lama (untuk log)
        Integer currentLevel = request.getCurrentLevel();
        Lecturer oldLecturer = request.getCurrentLecturer();

        // 🔹 5. Get Admin (untuk log)
        Lecturer adminLecturer = lecturerRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Admin tidak ditemukan"));

        // 🔹 6. Time
        LocalDateTime now = LocalDateTime.now();

        long responseDurationMinutes = Duration
                .between(request.getLastActionAt(), now)
                .toMinutes();

        // 🔹 7. Update Request (CORE REASSIGN)
        request.setCurrentLecturer(newLecturer);
        request.setLastActionAt(now);
        request.setExpiredAt(now.plusDays(3)); // reset SLA

        // 🔹 8. Create Log
        RequestLog requestLog = RequestLog.builder()
                .request(request)
                .fromLevel(currentLevel)
                .toLevel(currentLevel) // tetap sama
                .lecturer(newLecturer) // lecturer baru
                .action(LogAction.REASSIGNED)
                .note("Reassigned from " + oldLecturer.getName() +
                    " to " + newLecturer.getName() +
                    ": " + req.getReason())
                .responseDurationMinutes((int) responseDurationMinutes)
                .build();

        requestLogRepository.save(requestLog);

        // 🔹 9. Save Request
        requestRepository.save(request);

        // 🔹 10. Get Logs
        List<RequestLog> logs = requestLogRepository.findByRequestId(request.getId());

        // 🔥 EMAIL (SAFE + ASYNC)
        sendEmailIfExists(request);

        return requestMapper.ToDetailResponse(request, logs);
    }

    private void sendEmailIfExists(Request request) {
    try {
        if (request.getStudent() != null &&
            request.getStudent().getUser() != null &&
            request.getStudent().getUser().getEmail() != null) {

            emailService.sendStatusChangeEmail(request);
        }
    } catch (Exception e) {
        log.error("Gagal kirim email", e);
    }
}


}


