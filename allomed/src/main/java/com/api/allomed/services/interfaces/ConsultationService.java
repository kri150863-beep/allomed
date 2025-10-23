package com.api.allomed.services.interfaces;

import java.util.List;

import com.api.allomed.dtos.ConsultationDTO;
import com.api.allomed.entities.Consultation;
import com.api.allomed.exceptions.AppointmentNotFoundException;
import com.api.allomed.exceptions.ConsultationNotFoundException;

public interface ConsultationService {

    ConsultationDTO create(Consultation consultation) throws AppointmentNotFoundException;

    ConsultationDTO getById(Long id) throws ConsultationNotFoundException;

    ConsultationDTO getByAppointment(Long appointmentId) throws ConsultationNotFoundException;

    ConsultationDTO edit(Consultation consultation) throws ConsultationNotFoundException;

    List<ConsultationDTO> getConsultations();
}
