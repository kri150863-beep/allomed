package com.api.allomed.services.interfaces;

import java.util.List;

import org.springframework.data.domain.Page;

import com.api.allomed.dtos.AppointmentDTO;
import com.api.allomed.entities.Appointment;
import com.api.allomed.exceptions.AppointmentNotFoundException;
import com.api.allomed.exceptions.AvailabilityNotFoundException;
import com.api.allomed.exceptions.LocationNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;

public interface AppointmentService {
    
    List<AppointmentDTO> getAppointmentsUser(Long userId) throws UserNotFoundException;
    
    Page<AppointmentDTO> getAppointmentsUser(Long userId, int page, int size) throws UserNotFoundException;

    List<AppointmentDTO> getSecretaryAppointments(Long secretaryID) throws UserNotFoundException;
    
    Page<AppointmentDTO> getSecretaryAppointments(Long secretaryID, int page, int size) throws UserNotFoundException;

    AppointmentDTO getById(Long id) throws AppointmentNotFoundException;

    AppointmentDTO create(Appointment Appointment) throws UserNotFoundException, LocationNotFoundException;

    AppointmentDTO udpate(Appointment Appointment) throws UserNotFoundException;

    String delete(Long id);

    String editStatus(Appointment appointment) throws AppointmentNotFoundException, AvailabilityNotFoundException;
}
