package com.api.allomed.services.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import com.api.allomed.helpers.Showlog;
import org.springframework.stereotype.Service;

import com.api.allomed.dtos.ConsultationDTO;
import com.api.allomed.entities.Appointment;
import com.api.allomed.entities.Consultation;
import com.api.allomed.enums.StatutAppointmentEnum;
import com.api.allomed.exceptions.AppointmentNotFoundException;
import com.api.allomed.exceptions.ConsultationNotFoundException;
import com.api.allomed.mappers.ConsultationMapper;
import com.api.allomed.repository.AppointmentRepository;
import com.api.allomed.repository.ConsultationRepository;
import com.api.allomed.services.interfaces.ConsultationService;

@Service
public class ConsultationServiceImpl implements ConsultationService {

    private final ConsultationRepository consultationRepository;

    private final ConsultationMapper consultationMapper;

    private final AppointmentRepository appointmentRepository;

    public ConsultationServiceImpl(ConsultationRepository consultationRepository, ConsultationMapper consultationMapper, AppointmentRepository appointmentRepository) {
        this.consultationRepository = consultationRepository;
        this.consultationMapper = consultationMapper;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    public ConsultationDTO create(Consultation consultation) throws AppointmentNotFoundException {

        Long appointmentID = consultation.getAppointment().getId();
        Appointment appointment = appointmentRepository.findById(appointmentID)
                .orElseThrow(() -> {
                    showError("Appointment with ID '{}' not found.", appointmentID);
                    return new AppointmentNotFoundException("Appointment not found");
                });
        appointment.setStatusAppointment(StatutAppointmentEnum.PROGRESS);
        appointmentRepository.save(appointment);
        showlog("Fetching consultation with ID '{}'.", consultation.getAppointment().getId());

        Date date = new Date();
        LocalDateTime localDateTime = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();

        consultation.setAppointment(consultation.getAppointment());
        consultation.setCreatedAt(date);
        consultation.setUpdatedAt(date);
        consultation.setConsultationDate(localDateTime);

        Consultation savedConsultation = consultationRepository.save(consultation);
        showlog("Consultation with ID '{}' created successfully.", savedConsultation.getId());

        ConsultationDTO consultationDTO = consultationMapper.fromConsultationToConsultationDTO(savedConsultation);
        showlog("Consultation with ID '{}' mapped to ConsultationDTO.", savedConsultation.getId());

        return consultationDTO;
    }

    @Override
    public ConsultationDTO getById(Long id) throws ConsultationNotFoundException {

        Consultation consultation = consultationRepository.findById(id)
                .orElseThrow(() -> new ConsultationNotFoundException("Consultation not found with ID: " + id));
        showlog("Consultation with ID '{}' found.", id);
        return consultationMapper.fromConsultationToConsultationDTO(consultation);
    }

    @Override
    public ConsultationDTO getByAppointment(Long appointmentId) throws ConsultationNotFoundException {
        Consultation consultation = consultationRepository.findByAppointmentId(appointmentId);
        if (consultation == null) {
            throw new ConsultationNotFoundException("Consultation not found for appointment with ID: " + appointmentId);
        }
        return consultationMapper.fromConsultationToConsultationDTO(consultation);
    }

    @Override
    public ConsultationDTO edit(Consultation consultation) throws ConsultationNotFoundException {

        consultationRepository.findById(consultation.getId())
                .orElseThrow(() -> {
                    showError("Consultation with ID '{}' not found.", consultation.getId());
                    return new ConsultationNotFoundException("Consultation not found");
                });

        consultation.setUpdatedAt(new Date());
        Consultation savedConsultation = consultationRepository.save(consultation);
        showlog("Consultation with ID '{}' created successfully.", savedConsultation.getId());

        ConsultationDTO consultationDTO = consultationMapper.fromConsultationToConsultationDTO(savedConsultation);
        showlog("Consultation with ID '{}' mapped to ConsultationDTO.", savedConsultation.getId());

        return consultationDTO;
    }

    @Override
    public List<ConsultationDTO> getConsultations() {
        return consultationRepository.findAll().stream()
                .map(consultationMapper::fromConsultationToConsultationDTO)
                .collect(Collectors.toList());
    }

    private void showlog(String message, Object... args) {
        Showlog.show(ConsultationServiceImpl.class, message, args);
    }

    private void showError(String message, Object... args) {
        Showlog.error(ConsultationServiceImpl.class, message, args);
    }
}
