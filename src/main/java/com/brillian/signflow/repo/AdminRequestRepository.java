package com.brillian.signflow.repo;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.brillian.signflow.model.entities.Request;

@Repository
public interface AdminRequestRepository extends JpaRepository<Request, UUID> {

    // Count per status
    @Query("SELECT r.status, COUNT(r) FROM Request r GROUP BY r.status")
    List<Object[]> countByStatus();

    // Requests per month
    @Query("SELECT FUNCTION('TO_CHAR', r.createdAt, 'Mon') as month, COUNT(r) FROM Request r GROUP BY month ORDER BY month")
    List<Object[]> countByMonth();

    // Requests per faculty (via student -> faculty)
    @Query("SELECT f.name, COUNT(r) " +
        "FROM Request r " +
        "JOIN r.student s " +
        "JOIN s.studyProgram sp " +
        "JOIN sp.faculty f " +
        "GROUP BY f.name")
    List<Object[]> countByFaculty();


    // Requests per type
    @Query("SELECT rt.name, COUNT(r) " +
       "FROM Request r " +
       "JOIN r.requestType rt " +
       "GROUP BY rt.name")
    List<Object[]> countByType();


    
    // Top fastest lecturers
    @Query(value = """
        SELECT l.name, AVG(EXTRACT(EPOCH FROM (r.completed_at - r.created_at)) / 3600) AS avg_hours
        FROM request_logs rl
        JOIN requests r ON rl.request_id = r.id
        JOIN lecturers l ON rl.lecturer_id = l.id
        WHERE r.status = 'APPROVED'
        GROUP BY l.name
        ORDER BY avg_hours ASC
    """, nativeQuery = true)
    List<Object[]> topLecturersFastest();

    // Top slowest lecturers
    @Query(value = """
        SELECT l.name, AVG(EXTRACT(EPOCH FROM (r.completed_at - r.created_at)) / 3600) AS avg_hours
        FROM request_logs rl
        JOIN requests r ON rl.request_id = r.id
        JOIN lecturers l ON rl.lecturer_id = l.id
        WHERE r.status = 'APPROVED'
        GROUP BY l.name
        ORDER BY avg_hours DESC
    """, nativeQuery = true)
    List<Object[]> topLecturersSlowest();


}

