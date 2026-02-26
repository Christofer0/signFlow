package com.brillian.signflow.repo.view;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.brillian.signflow.model.view.LecturerDashboardView;

public interface LecturerDashboardRepository extends JpaRepository<LecturerDashboardView, UUID> {
    
    @Query("SELECT v FROM LecturerDashboardView v WHERE v.lecturerId = :lecturerId")
    Optional<LecturerDashboardView> getDashboard(UUID lecturerId);

}