package com.api.allomed.services.impl;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import com.api.allomed.helpers.Showlog;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.api.allomed.dtos.AppointmentDTO;
import com.api.allomed.dtos.DoctorSecretaryDTO;
import com.api.allomed.dtos.SecretaryDTO;
import com.api.allomed.entities.Appointment;
import com.api.allomed.enums.StatutAppointmentEnum;
import com.api.allomed.exceptions.AppointmentAlreadyCreatedException;
import com.api.allomed.exceptions.AppointmentNotFoundException;
import com.api.allomed.exceptions.AvailabilityNotFoundException;
import com.api.allomed.exceptions.LocationNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.externals.email.EmailSender;
import com.api.allomed.externals.email.EmailTemplateUtil;
import com.api.allomed.mappers.AppointmentMapper;
import com.api.allomed.repository.AppointmentRepository;
import com.api.allomed.repository.LocationRepository;
import com.api.allomed.repository.UserRepository;
import com.api.allomed.services.interfaces.AppointmentService;
import com.api.allomed.services.interfaces.DoctorSecretaryService;

import jakarta.persistence.PersistenceException;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;

    private final UserRepository userRepository;

    private final LocationRepository locationRepository;

    private final AppointmentMapper appointmentMapper;

    private final DoctorSecretaryService doctorSecretaryService;

    private final EmailSender emailSender;

    private final EmailTemplateUtil emailTemplateUtil;

    public AppointmentServiceImpl(
            AppointmentRepository appointmentRepository, UserRepository userRepository,
            LocationRepository locationRepository,
            AppointmentMapper appointmentMapper, DoctorSecretaryService doctorSecretaryService, EmailSender emailSender,
            EmailTemplateUtil emailTemplateUtil) {
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.locationRepository = locationRepository;
        this.appointmentMapper = appointmentMapper;
        this.doctorSecretaryService = doctorSecretaryService;
        this.emailSender = emailSender;
        this.emailTemplateUtil = emailTemplateUtil;
    }

    @Override
    public List<AppointmentDTO> getAppointmentsUser(Long userId) throws UserNotFoundException {

        showlog("Fetching Appointments for User with ID '{}'.", userId);
        List<Appointment> appointments = appointmentRepository.findByApplicantIdOrProviderId(userId, userId);
        showlog("Fetching Appointments for User with ID '{}'.", userId);

        return appointments.stream()
                .map(appointmentMapper::fromAppointmentToAppointmentDTO)
                .toList();
    }

    @Override
    public Page<AppointmentDTO> getAppointmentsUser(Long userId, int page, int size) throws UserNotFoundException {

        showlog("Fetching Appointments for User with ID '{}'.", userId);
        // Fetch appointments for the linked doctors
        Pageable pageable = PageRequest.of(page, size);
        Page<Appointment> appointments = appointmentRepository.findByApplicantIdOrProviderId(userId, userId, pageable);
        showlog("Successfully fetched Appointments for User with ID '{}'.", userId);

        return appointments.map(appointmentMapper::fromAppointmentToAppointmentDTO);
    }

    @Override
    public Page<AppointmentDTO> getSecretaryAppointments(Long secretaryID, int page, int size)
            throws UserNotFoundException {

        showlog("Fetching Linked Doctors for Secretary with ID '{}'.", secretaryID);
        List<DoctorSecretaryDTO> doctors = doctorSecretaryService.getActiveLinkedDoctorsForSecretary(secretaryID);
        showlog("Successfully fetched Linked Doctors for Secretary with ID '{}'.", secretaryID);
        List<Long> doctorIds = doctors.stream()
                .map(doc -> doc.getDoctor().getId())
                .collect(Collectors.toList());

        // Fetch appointments for the linked doctors
        Pageable pageable = PageRequest.of(page, size);
        Page<Appointment> paginatedAppointments = appointmentRepository
                .findByApplicantIdInOrProviderIdIn(doctorIds, doctorIds, pageable);

        return paginatedAppointments
                .map(appointmentMapper::fromAppointmentToAppointmentDTO);
    }

    @Override
    public List<AppointmentDTO> getSecretaryAppointments(Long secretaryID) throws UserNotFoundException {

        showlog("fetching linked Doctors for secretary ID '{}'", secretaryID);
        List<Long> doctorIds = doctorSecretaryService.getActiveLinkedDoctorsForSecretary(secretaryID).stream()
                .map(doc -> doc.getDoctor().getId())
                .toList();
        if (doctorIds.isEmpty()) {
            return List.of(); // No linked doctors
        }
        List<Appointment> appointments = appointmentRepository
                .findByApplicantIdInOrProviderIdIn(doctorIds, doctorIds);
        showlog("fetched {} appointments", appointments.size());
        return appointments.stream()
                .map(appointmentMapper::fromAppointmentToAppointmentDTO)
                .toList();
    }

    @Override
    public AppointmentDTO getById(Long id) throws AppointmentNotFoundException {

        showlog("fetching Appointment with ID '{}'.", id);
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> {
                    showlog("Appointment with ID '{}' not found.", id);
                    return new AppointmentNotFoundException("Appointment not found");
                });
        showlog("Successfully fetched Appointment with ID '{}'.", id);

        return appointmentMapper.fromAppointmentToAppointmentDTO(appointment);
    }

    @Override
    public AppointmentDTO create(Appointment appointment)
            throws UserNotFoundException, LocationNotFoundException, AppointmentAlreadyCreatedException {

        showlog("Fetching user Applicant with ID '{}'.", appointment.getApplicant().getId());
        userRepository.findById(appointment.getApplicant().getId())
                .orElseThrow(() -> {
                    showlog("User with ID '{}' not found.", appointment.getApplicant().getId());
                    return new UserNotFoundException("User Applicant not found");
                });
        showlog("Fetching user Provider with ID '{}'.", appointment.getProvider().getId());
        userRepository.findById(appointment.getProvider().getId())
                .orElseThrow(() -> {
                    showlog("User with ID '{}' not found.", appointment.getProvider().getId());
                    return new UserNotFoundException("User Provider not found");
                });
        showlog("Fetching Location with ID '{}'.", appointment.getProvider().getId());
        locationRepository.findById(appointment.getLocation().getId())
                .orElseThrow(() -> {
                    showlog("Location with ID '{}' not found.", appointment.getLocation().getId());
                    return new LocationNotFoundException("Location not found");
                });

        showlog("Saving appointment with ID '{}'.", appointment.getId());
        appointment.setCreatedAt(new Date());
        appointment.setUpdatedAt(new Date());
        appointment.setStatusAppointment(StatutAppointmentEnum.PENDING);

        try {
            appointmentRepository.save(appointment);
        } catch (DataIntegrityViolationException ex) {
            throw new AppointmentAlreadyCreatedException(
                    "appointment already created!");
        } catch (PersistenceException ex) {
            throw new RuntimeException("Error while saving appointment: " + ex.getMessage());
        }

        showlog("Appointment with ID '{}' successfully saved.", appointment.getId());
        AppointmentDTO appointmentDTO = appointmentMapper.fromAppointmentToAppointmentDTO(appointment);
        showlog("Mapped achievement to AppointmentDTO for ID '{}'.", appointment.getId());

        String emailBodyThanks = emailTemplateUtil.sendEmailThanks(appointmentDTO);
        emailSender.sendEmail(appointmentDTO.getApplicant().getEmail(), emailBodyThanks);

        String emailBodyAlert = emailTemplateUtil.sendEmailAlertAppointment(appointmentDTO, null);
        emailSender.sendEmail(appointmentDTO.getProvider().getEmail(), emailBodyAlert);

        List<SecretaryDTO> secretaries = doctorSecretaryService
                .getActiveLinkedSecretary(appointment.getProvider().getId());
        if (!secretaries.isEmpty()) {
            for (SecretaryDTO secretary : secretaries) {
                String emailBodyAlertS = emailTemplateUtil.sendEmailAlertAppointment(appointmentDTO,
                        secretary.getFirstName() + ' ' + secretary.getLastName());
                emailSender.sendEmail(secretary.getEmail(), emailBodyAlertS);
            }
        }

        return appointmentDTO;
    }

    @Override
    public AppointmentDTO udpate(Appointment appointment) {

        showlog("Saving appointment with ID '{}'.", appointment.getId());
        appointment.setUpdatedAt(new Date());
        appointmentRepository.save(appointment);
        showlog("Appointment with ID '{}' successfully saved.", appointment.getId());

        AppointmentDTO appointmentDTO = appointmentMapper.fromAppointmentToAppointmentDTO(appointment);
        showlog("Mapped Appointment with ID '{}' to AppointmentDTO.", appointment.getId());

        return appointmentDTO;
    }

    @Override
    public String delete(Long id) {

        showlog("Attempting to delete Appointment with ID '{}'.", id);
        appointmentRepository.deleteById(id);
        showlog("Successfully deleted Appointment with ID '{}'.", id);

        return "Appointment deleted successfully";
    }

    @Override
    public String editStatus(Appointment appointment)
            throws AppointmentNotFoundException, AvailabilityNotFoundException {
        showlog("Fetching Appointment with ID '{}'.", appointment.getId());
        appointmentRepository.findById(appointment.getId())
                .orElseThrow(() -> {
                    showlog("Appointment with ID '{}' not found.", appointment.getId());
                    return new AppointmentNotFoundException("Appointment not found");
                });

        StatutAppointmentEnum status = appointment.getStatusAppointment();
        appointment.setUpdatedAt(new Date());
        appointment.setStatusAppointment(status);
        appointmentRepository.save(appointment);

        return "status is now " + status.name();
    }

    private void showlog(String message, Object ID) {
        Showlog.show(AppointmentServiceImpl.class, message, ID);
    }

}
