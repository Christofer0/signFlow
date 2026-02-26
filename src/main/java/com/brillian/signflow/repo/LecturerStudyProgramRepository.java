package com.brillian.signflow.repo;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.brillian.signflow.model.entities.LecturerStudyProgram;

@Repository
public interface LecturerStudyProgramRepository extends JpaRepository<LecturerStudyProgram, UUID> {
    

    @Query("""
        SELECT lsp FROM LecturerStudyProgram lsp
        JOIN FETCH lsp.lecturer l
        JOIN FETCH l.user u
        WHERE lsp.studyProgram.id = :studyProgramId
        AND lsp.isActive = true
    """)
    Page<LecturerStudyProgram> findActiveByStudyProgram(
            @Param("studyProgramId") UUID studyProgramId,
            Pageable pageable
    );

    @Query("""
        SELECT lsp
        FROM LecturerStudyProgram lsp
        WHERE lsp.lecturer.id = :lecturerId
        AND lsp.isActive = true
    """)
    Page<LecturerStudyProgram> findStudyProgramByLecturerId(
        @Param("lecturerId") UUID lecturerId,
        Pageable pageable
    );

    @Query("""
        SELECT lsp
        FROM LecturerStudyProgram lsp
        WHERE lsp.isActive = isStructural
    """)
    Page<LecturerStudyProgram> findIsStructuralIsActive(
        @Param("isStructural") Boolean isStructural,
        Pageable pageable
    );

    @Query("""
        SELECT lsp
        FROM LecturerStudyProgram lsp
        WHERE lsp.lecturer.id = :lecturerId
        AND lsp.isActive = true
    """)
    LecturerStudyProgram findByLecturerId(
        @Param("lecturerId") UUID lecturerId
    );

    





    
}

