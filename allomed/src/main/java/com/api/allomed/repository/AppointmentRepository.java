package com.api.allomed.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.api.allomed.entities.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    Page<Appointment> findByApplicantIdOrProviderId(Long applicant, Long provider, Pageable pageable);

    List<Appointment> findByApplicantIdOrProviderId(Long applicant, Long provider);

    List<Appointment> findByApplicantIdInOrProviderIdIn(List<Long> applicantIds, List<Long> providerIds);

    Page<Appointment> findByApplicantIdInOrProviderIdIn(List<Long> applicantIds, List<Long> providerIds,
            Pageable pageable);

}
