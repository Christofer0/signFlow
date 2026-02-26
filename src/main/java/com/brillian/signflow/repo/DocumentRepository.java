package com.brillian.signflow.repo;

import com.brillian.signflow.model.entities.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DocumentRepository extends JpaRepository<Document, UUID> {

    // Find by student ID
    @Query("SELECT d FROM Document d " +
           "WHERE d.student.id = :studentId " +
           "ORDER BY d.createdAt DESC")
    Page<Document> findByStudentId(@Param("studentId") UUID studentId, Pageable pageable);
    // @Query("SELECT d FROM Document d "+
    //     "WHERE d.student.id = :studentId ")
    // Document findStudentIdByUserId(@Param("userId") UUID userId); 
    
    // @Query("SELECT d FROM Document d "+
    //     "WHERE d.id = :userId "+
    //     "AND d.student = :studentId ")
    // Document findStudentAndDocument(@Param("userId") UUID userId,@Param("documentId") UUID documentId ); 

    // Find by student ID (List)
    List<Document> findByStudentIdOrderByCreatedAtDesc(UUID studentId);

    // Find latest version of document by title
    @Query("SELECT d FROM Document d " +
           "WHERE d.student.id = :studentId " +
           "AND d.title = :title " +
           "ORDER BY d.version DESC")
    List<Document> findByStudentIdAndTitle(
        @Param("studentId") UUID studentId,
        @Param("title") String title
    );
}