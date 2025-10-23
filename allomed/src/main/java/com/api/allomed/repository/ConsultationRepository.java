package com.api.allomed.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.api.allomed.entities.Consultation;

public interface ConsultationRepository extends JpaRepository<Consultation, Long> {
    
    // get consultation by appointment
    Consultation findByAppointmentId(Long appointmentId);
}
