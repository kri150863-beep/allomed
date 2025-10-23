package com.api.allomed.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.api.allomed.entities.FileConsultation;

public interface FileConsultationRepositorys extends JpaRepository<FileConsultation, Long> {

    @Query("SELECT f FROM FileConsultation f WHERE f.consultation.id = :consultationId")
    List<FileConsultation> findFilesByConsultationId(@Param("consultationId") Long consultationId);
}
