package com.api.allomed.mappers;

import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.api.allomed.dtos.AppointmentDTO;
import com.api.allomed.entities.Appointment;
import com.api.allomed.entities.FileProfile;
import com.api.allomed.entities.User;
import com.api.allomed.repository.FileProfileRepository;

@Component
public class AppointmentMapper {

    private final LocationMapper locationMapper;

    private final UserRequestMapper userRequestMapper;

    private final FileProfileRepository fileProfileRepository;

    public AppointmentMapper(LocationMapper locationMapper, UserRequestMapper userRequestMapper, FileProfileRepository fileProfileRepository) {
        this.locationMapper = locationMapper;
        this.userRequestMapper = userRequestMapper;
        this.fileProfileRepository = fileProfileRepository;
    }

    // Convert Appointment to AppointmentDTO
    public AppointmentDTO fromAppointmentToAppointmentDTO(Appointment appointment) {

        AppointmentDTO appointmentDTO = new AppointmentDTO();
        appointmentDTO.setLocation(locationMapper.fromLocationToLocationDTO(appointment.getLocation()));

        User applicant = appointment.getApplicant();
        List<FileProfile> files = fileProfileRepository.findByUser(applicant.getId());
        applicant.setFileProfile(files);

        appointmentDTO.setApplicant(userRequestMapper.fromUserRequestToUserRequestDTO(appointment.getApplicant()));

        appointmentDTO.setProvider(userRequestMapper.fromUserRequestToUserRequestDTO(appointment.getProvider()));
        appointmentDTO.setStatusAppointment(appointment.getStatusAppointment().name());
        BeanUtils.copyProperties(appointment, appointmentDTO);
        return appointmentDTO;
    }
}
