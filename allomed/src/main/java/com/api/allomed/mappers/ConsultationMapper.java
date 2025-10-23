package com.api.allomed.mappers;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.api.allomed.dtos.ConsultationDTO;
import com.api.allomed.entities.Consultation;
import com.api.allomed.services.interfaces.AppointmentService;

@Component
public class ConsultationMapper {

    private final AppointmentService appointmentService;

    public ConsultationMapper(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    // Convert Consultation to ConsultationDTO
    public ConsultationDTO fromConsultationToConsultationDTO(Consultation consultation) {

        ConsultationDTO consultationDTO = new ConsultationDTO();
        BeanUtils.copyProperties(consultation, consultationDTO);
        consultationDTO
                .setAppointment(appointmentService.getById(consultation.getAppointment().getId()));

        return consultationDTO;
    }

    // Convert ConsultationDTO to Consultation
    public Consultation fromConsultationDTOToConsultation(ConsultationDTO consultationDTO) {
        Consultation consultation = new Consultation();
        BeanUtils.copyProperties(consultationDTO, consultation);
        return consultation;
    }
}
