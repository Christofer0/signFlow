package com.brillian.signflow.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.brillian.signflow.dto.response.RequestLogResponse;
import com.brillian.signflow.dto.response.requestResponse.DocumentInfo;
import com.brillian.signflow.dto.response.requestResponse.LecturerInfo;
import com.brillian.signflow.dto.response.requestResponse.RequestDetailResponse;
import com.brillian.signflow.dto.response.requestResponse.RequestLogInfo;
import com.brillian.signflow.dto.response.requestResponse.RequestResponse;
import com.brillian.signflow.dto.response.requestResponse.RequestTypeInfo;
import com.brillian.signflow.dto.response.requestResponse.StudentInfo;
import com.brillian.signflow.dto.response.requestResponse.StudyProgramInfo;
import com.brillian.signflow.model.entities.Document;
import com.brillian.signflow.model.entities.Lecturer;
import com.brillian.signflow.model.entities.Request;
import com.brillian.signflow.model.entities.RequestLog;
import com.brillian.signflow.model.entities.RequestType;
import com.brillian.signflow.model.entities.Student;
import com.brillian.signflow.model.entities.StudyProgram;

import io.micrometer.common.lang.NonNull;

@Component
public class RequestMapper {

    public RequestResponse ToResponse(@NonNull Request req){
        return RequestResponse.builder()
                .id(req.getId())
                .requestNumber(req.getRequestNumber())
                .studentId(req.getStudent().getId())
                .studentName(req.getStudent().getName())
                .requestTypeId(req.getRequestType().getId())
                .documentId(
                    req.getDocument() != null ? req.getDocument().getId() : null
                )
                .currentLevel(req.getCurrentLevel())
                .currentLecturerId(req.getCurrentLecturer().getId())
                .currentLecturerName(req.getCurrentLecturer().getName())
                .status(req.getStatus())
                .rejectionReason(req.getRejectionReason())
                .expiredAt(req.getExpiredAt())
                .lastActionAt(req.getLastActionAt())
                .completedAt(req.getCompletedAt())
                .createdAt(req.getCreatedAt())
                .updatedAt(req.getUpdatedAt())
                .build();
    }
    public RequestResponse ToHistoryResponse(@NonNull Request req){
        return RequestResponse.builder()
                .id(req.getId())
                .requestNumber(req.getRequestNumber())
                .studentId(req.getStudent().getId())
                .studentName(req.getStudent().getName())
                .requestTypeId(req.getRequestType().getId())
                .documentId(
                    req.getDocument() != null ? req.getDocument().getId() : null
                )
                .status(req.getStatus())
                .rejectionReason(req.getRejectionReason())
                .expiredAt(req.getExpiredAt())
                .lastActionAt(req.getLastActionAt())
                .completedAt(req.getCompletedAt())
                .createdAt(req.getCreatedAt())
                .updatedAt(req.getUpdatedAt())
                .build();
    }

    
    public RequestDetailResponse ToDetailResponse(
        Request req,
        List<RequestLog> logs
) {
    return RequestDetailResponse.builder()
        // ===== Request =====
        .id(req.getId())
        .requestNumber(req.getRequestNumber())
        .status(req.getStatus().name())
        .currentLevel(req.getCurrentLevel())
        .expiredAt(req.getExpiredAt())
        .createdAt(req.getCreatedAt())
        .lastActionAt(req.getLastActionAt())

        // ===== Request Type =====
        .requestType(mapRequestType(req.getRequestType()))

        // ===== Student =====
        .student(mapStudent(req.getStudent()))

        // ===== Document =====
        .document(req.getDocument() != null
            ? mapDocument(req.getDocument())
            : null
        )

        // ===== Current Lecturer =====
        .currentLecturer(req.getCurrentLecturer() != null
            ? mapLecturer(req.getCurrentLecturer())
            : null
        )

        // ===== Logs =====
        .logs(
            logs.stream()
                .map(this::mapRequestLog)
                .toList()
        )
        .build();
}


    private RequestTypeInfo mapRequestType(RequestType rt) {
        return RequestTypeInfo.builder()
            .id(rt.getId())
            .name(rt.getName())
            .build();
    }

    private StudentInfo mapStudent(Student s) {
        return StudentInfo.builder()
            .id(s.getId())
            .name(s.getName())
            .studyProgram(
                s.getStudyProgram() != null
                    ? mapStudyProgram(s.getStudyProgram())
                    : null
            )
            .build();
    }

    private StudyProgramInfo mapStudyProgram(StudyProgram sp) {
        return StudyProgramInfo.builder()
            .id(sp.getId())
            .name(sp.getName())
            .build();
    }

    private DocumentInfo mapDocument(Document d) {
        return DocumentInfo.builder()
            .id(d.getId())
            .title(d.getTitle())
            .filePath(d.getFilePath())
            .mimeType(d.getMimeType())
            .fileSize(d.getFileSize())
            .build();
    }

    private LecturerInfo mapLecturer(Lecturer l) {
        return LecturerInfo.builder()
            .id(l.getId())
            .name(l.getName())
            .build();
    }

    private RequestLogInfo mapRequestLog(RequestLog log) {
        return RequestLogInfo.builder()
            .fromLevel(log.getFromLevel())
            .toLevel(log.getToLevel())
            .action(log.getAction().name())
            .lecturerName(
                log.getLecturer() != null
                    ? log.getLecturer().getName()
                    : null
            )
            .note(log.getNote())
            .responseDurationMinutes(log.getResponseDurationMinutes())
            .actionTime(log.getActionTime())
            .build();
    }

    public List<RequestLogResponse> mapRequestLog(List<RequestLog> logs){
        if (logs == null || logs.isEmpty()) return List.of();

        return logs.stream()
            .map(this::mapLog)
            .toList();
    }

    private RequestLogResponse mapLog(RequestLog log){
        return RequestLogResponse.builder()
            .fromLevel(log.getFromLevel())
            .toLevel(log.getToLevel())
            .action(log.getAction().name())
            .lecturerName(
                log.getLecturer() != null 
                    ? log.getLecturer().getName() 
                    : null
            )
            .note(log.getNote())
            .responseDurationMinutes(log.getResponseDurationMinutes())
            .actionTime(log.getActionTime())
            .build();
    }


}

