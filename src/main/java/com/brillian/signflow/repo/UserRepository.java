package com.brillian.signflow.repo;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.brillian.signflow.model.entities.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    // Find by nomor induk
    Optional<User> findByNomorInduk(String nomorInduk);

    // Find by email
    Optional<User> findByEmail(String email);

    // Check if nomor induk exists
    boolean existsByNomorInduk(String nomorInduk);

    // Check if email exists
    boolean existsByEmail(String email);

    // Find user with roles (EAGER loading to avoid LazyInitializationException)
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles WHERE u.nomorInduk = :nomorInduk")
    Optional<User> findByNomorIndukWithRoles(@Param("nomorInduk") String nomorInduk);

    // Find user by ID with roles
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles WHERE u.id = :id")
    Optional<User> findByIdWithRoles(@Param("id") UUID id);

    // Find active users only
    Optional<User> findByNomorIndukAndIsActiveTrue(String nomorInduk);

    // Find user with student profile
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.student s LEFT JOIN FETCH s.studyProgram sp LEFT JOIN FETCH sp.faculty WHERE u.id = :id")
    Optional<User> findByIdWithStudentProfile(@Param("id") UUID id);

    // Find user with lecturer profile
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.lecturer WHERE u.id = :id")
    Optional<User> findByIdWithLecturerProfile(@Param("id") UUID id);
}

