package com.brillian.signflow.repo;

import com.brillian.signflow.model.entities.StudyProgram;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudyProgramRepository extends JpaRepository<StudyProgram, UUID> {

    // Find by code
    Optional<StudyProgram> findByCode(String code);

    // Find with faculty details
    @Query("SELECT sp FROM StudyProgram sp " +
           "LEFT JOIN FETCH sp.faculty " +
           "WHERE sp.id = :id")
    Optional<StudyProgram> findByIdWithFaculty(@Param("id") UUID id);

    // Find by faculty ID
    @Query("SELECT sp FROM StudyProgram sp " +
           "LEFT JOIN FETCH sp.faculty " +
           "WHERE sp.faculty.id = :facultyId AND sp.isActive = true " +
           "ORDER BY sp.name ASC")
    List<StudyProgram> findByFacultyIdAndIsActiveTrue(@Param("facultyId") UUID facultyId);

    // Find active study programs
    @Query("SELECT sp FROM StudyProgram sp " +
           "LEFT JOIN FETCH sp.faculty " +
           "WHERE sp.isActive = true " +
           "ORDER BY sp.name ASC")
    List<StudyProgram> findAllActive();

    // Find with pagination
    @Query("SELECT sp FROM StudyProgram sp " +
           "LEFT JOIN FETCH sp.faculty")
    Page<StudyProgram> findAllWithFaculty(Pageable pageable);

    // Check if code exists
    boolean existsByCode(String code);

    // Search study programs
    @Query("SELECT sp FROM StudyProgram sp " +
           "LEFT JOIN FETCH sp.faculty f " +
           "WHERE LOWER(sp.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(sp.code) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(f.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<StudyProgram> searchStudyPrograms(@Param("keyword") String keyword, Pageable pageable);
}
