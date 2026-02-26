package com.brillian.signflow.repo.view;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.brillian.signflow.model.view.KpiSummaryView;


public interface KpiSummaryRepository extends JpaRepository<KpiSummaryView, String>{

    @Query("SELECT v FROM KpiSummaryView v WHERE v.lecturerNomorInduk = :nomorInduk")
    Optional<KpiSummaryView> findByNomorInduk(String nomorInduk);
    
} 
