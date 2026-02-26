package com.brillian.signflow.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.brillian.signflow.model.entities.Student;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentRepository extends JpaRepository<Student, UUID> {

    // Find by user ID
    Optional<Student> findByUserId(UUID userId);

    boolean existsByUserIdAndIsActiveTrue(UUID userId);

    // Find student with complete profile (user, study program, faculty)
    @Query("SELECT s FROM Student s " +
           "LEFT JOIN FETCH s.user u " +
           "LEFT JOIN FETCH s.studyProgram sp " +
           "LEFT JOIN FETCH sp.faculty " +
           "WHERE s.id = :id")
    Optional<Student> findByIdWithDetails(@Param("id") UUID id);

    // Find student by user nomor induk
    @Query("SELECT s FROM Student s " +
           "LEFT JOIN FETCH s.user u " +
           "LEFT JOIN FETCH s.studyProgram sp " +
           "LEFT JOIN FETCH sp.faculty " +
           "WHERE u.nomorInduk = :nomorInduk")
    Optional<Student> findByUserNomorInduk(@Param("nomorInduk") String nomorInduk);

    // Find all students with pagination
    @Query("SELECT s FROM Student s " +
           "LEFT JOIN FETCH s.user u " +
           "LEFT JOIN FETCH s.studyProgram sp " +
           "LEFT JOIN FETCH sp.faculty")
    Page<Student> findAllWithDetails(Pageable pageable);

    // Find by study program
    @Query("SELECT s FROM Student s " +
           "LEFT JOIN FETCH s.user u " +
           "WHERE s.studyProgram.id = :studyProgramId")
    Page<Student> findByStudyProgramId(@Param("studyProgramId") UUID studyProgramId, Pageable pageable);

    // Find by batch year
    @Query("SELECT s FROM Student s " +
           "LEFT JOIN FETCH s.user u " +
           "WHERE s.batchYear = :batchYear")
    Page<Student> findByBatchYear(@Param("batchYear") Integer batchYear, Pageable pageable);

    // Search students by name or nomor induk
    @Query("SELECT s FROM Student s " +
           "LEFT JOIN FETCH s.user u " +
           "LEFT JOIN FETCH s.studyProgram sp " +
           "WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(u.nomorInduk) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Student> searchStudents(@Param("keyword") String keyword, Pageable pageable);

    // Check if student exists for user
    boolean existsByUserId(UUID userId);

    @Query("SELECT s FROM Student s " +
           "WHERE s.user.id = :userId " +
           "AND s.isActive = true")
   Optional<Student> findActiveByUserId(
        @Param("userId") UUID userId
    );
}