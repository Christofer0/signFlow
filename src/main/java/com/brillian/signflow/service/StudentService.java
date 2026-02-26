package com.brillian.signflow.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.brillian.signflow.dto.request.update.UpdateStudentProfileRequest;
import com.brillian.signflow.dto.response.StudentResponse;
import com.brillian.signflow.exception.ResourceNotFoundException;
import com.brillian.signflow.model.entities.Student;
import com.brillian.signflow.repo.StudentRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@SuppressWarnings("null")
@Slf4j
@Service
@RequiredArgsConstructor
public class StudentService {
    
    private final StudentRepository studentRepository;

    @Transactional(readOnly = true)
    public StudentResponse getStudentById(UUID studentId){
        Student student = studentRepository.findByIdWithDetails(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));

        return mapToStudentResponse(student);
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentByNomorInduk(String nomorInduk){
        Student student = studentRepository.findByUserNomorInduk(nomorInduk)
            .orElseThrow(() -> new ResourceNotFoundException("Student", "id",nomorInduk));

        return mapToStudentResponse(student);
    }
    
    @Transactional(readOnly = true)
    public StudentResponse getStudentByUserId(UUID userId){
    Student student = studentRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Student", "id",userId));

        return mapToStudentResponse(student);
    }

    @Transactional(readOnly = true)
    public Page<StudentResponse> getAllStudents(Pageable pageable){
        return studentRepository.findAll(pageable)
            .map(this::mapToStudentResponse);
    }

    @Transactional(readOnly = true)
    public Page<StudentResponse> getStudentsByStudyProgram(UUID studyProgramId, Pageable pageable){
        return studentRepository.findByStudyProgramId(studyProgramId, pageable)
            .map(this::mapToStudentResponse);
    }

    @Transactional(readOnly = true)
    public Page<StudentResponse> getStudentsByBatchYear(Integer batchYear, Pageable pageable){
        return studentRepository.findByBatchYear(batchYear, pageable)
            .map(this::mapToStudentResponse);
    }
    
    @Transactional(readOnly = true)
    public Page<StudentResponse> searchStudents(String keayword, Pageable pageable){
        return studentRepository.searchStudents(keayword, pageable)
            .map(this::mapToStudentResponse);
    }

    @Transactional
    public StudentResponse updateProfile(UUID studentId, UpdateStudentProfileRequest request){
        log.info("Updating profile for student {}", studentId);
        
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student", "Id",studentId));

            if(request.getPhone() != null){
                student.setPhone(request.getPhone());
            }
            if(request.getAddress() != null){
                student.setAddress(request.getAddress());
            }

            Student updateStudent = studentRepository.save(student);

            log.info("Profile update for student {}", studentId);

            return mapToStudentResponse(updateStudent);
        
    }

    private StudentResponse mapToStudentResponse(Student student){
        return StudentResponse.builder()
                .id(student.getId())
                .nomorInduk(student.getUser().getNomorInduk())
                .name(student.getName())
                .email(student.getUser().getEmail())
                .studyProgramCode(student.getStudyProgram().getCode())
                .studyProgramName(student.getStudyProgram().getName())
                .facultyName(student.getStudyProgram().getFaculty().getName())
                .batchYear(student.getBatchYear())
                .phone(student.getPhone())
                .address(student.getAddress())
                .isActive(student.getIsActive())
                .createdAt(student.getCreatedAt())
                .build();
    }

}
