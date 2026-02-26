package com.brillian.signflow.repo;

import com.brillian.signflow.model.entities.Lecturer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LecturerRepository extends JpaRepository<Lecturer, UUID> {

    // Find by user ID
    Optional<Lecturer> findByUserId(UUID userId);

    // Find lecturer with complete profile
    @Query("SELECT l FROM Lecturer l " +
           "LEFT JOIN FETCH l.user u " +
           "WHERE l.id = :id")
    Optional<Lecturer> findByIdWithDetails(@Param("id") UUID id);

    // Find lecturer by user nomor induk
    @Query("SELECT l FROM Lecturer l " +
           "LEFT JOIN FETCH l.user u " +
           "WHERE u.nomorInduk = :nomorInduk")
    Optional<Lecturer> findByUserNomorInduk(@Param("nomorInduk") String nomorInduk);

    // Find all lecturers with pagination
    @Query("SELECT l FROM Lecturer l " +
           "LEFT JOIN FETCH l.user u")
    Page<Lecturer> findAllWithDetails(Pageable pageable);

    // Search lecturers by name or nomor induk
    @Query("SELECT l FROM Lecturer l " +
           "LEFT JOIN FETCH l.user u " +
           "WHERE LOWER(l.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(u.nomorInduk) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Lecturer> searchLecturers(@Param("keyword") String keyword, Pageable pageable);

    // Find active lecturers
    @Query("SELECT l FROM Lecturer l " +
           "LEFT JOIN FETCH l.user u " +
           "WHERE l.isActive = true")
    Page<Lecturer> findAllActive(Pageable pageable);

    // Check if lecturer exists for user
    boolean existsByUserId(UUID userId);
}
