package com.brillian.signflow.repo;

import com.brillian.signflow.model.entities.Faculty;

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
public interface FacultyRepository extends JpaRepository<Faculty, UUID> {

    // Find by code
    Optional<Faculty> findByCode(String code);

    // Find active faculties
    List<Faculty> findByIsActiveTrueOrderByNameAsc();


    // Find with pagination
    Page<Faculty> findByIsActiveTrue(Pageable pageable);

    // Check if code exists
    boolean existsByCode(String code);

    // Search faculties
    @Query("SELECT f FROM Faculty f " +
           "WHERE LOWER(f.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(f.code) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Faculty> searchFaculties(@Param("keyword") String keyword, Pageable pageable);
}