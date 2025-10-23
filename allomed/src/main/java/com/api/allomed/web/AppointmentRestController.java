package com.api.allomed.web;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.api.allomed.dtos.AppointmentDTO;
import com.api.allomed.entities.Appointment;
import com.api.allomed.exceptions.AppointmentAlreadyCreatedException;
import com.api.allomed.exceptions.AppointmentNotFoundException;
import com.api.allomed.exceptions.AvailabilityNotFoundException;
import com.api.allomed.exceptions.LocationNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.services.interfaces.AppointmentService;

@RestController
@RequestMapping("/appointment")
public class AppointmentRestController {

    private final AppointmentService appointmentService;

    public AppointmentRestController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping("/all/{userId}")
    public Page<AppointmentDTO> getAppointmentByUser(@PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) throws UserNotFoundException {
        return appointmentService.getAppointmentsUser(userId, page, size);
    }

    @GetMapping("/all2/{userId}")
    public List<AppointmentDTO> getAppointmentByUser(@PathVariable Long userId) throws UserNotFoundException {
        return appointmentService.getAppointmentsUser(userId);
    }

    @GetMapping("/all/secretary/{secretaryID}")
    public Page<AppointmentDTO> getAppointmentSecretary(@PathVariable Long secretaryID,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) throws UserNotFoundException {
        return appointmentService.getSecretaryAppointments(secretaryID, page, size);
    }

    @GetMapping("/all2/secretary/{secretaryID}")
    public List<AppointmentDTO> getAppointmentSecretary(@PathVariable Long secretaryID) throws UserNotFoundException {
        return appointmentService.getSecretaryAppointments(secretaryID);
    }

    @PostMapping
    public AppointmentDTO createAppointment(@RequestBody Appointment appointment)
            throws UserNotFoundException, LocationNotFoundException, AppointmentAlreadyCreatedException {
        return appointmentService.create(appointment);
    }

    @PutMapping()
    public AppointmentDTO updateAppointment(@RequestBody Appointment appointment) {
        return appointmentService.udpate(appointment);
    }

    @GetMapping("/{id}")
    public AppointmentDTO getAppointment(@PathVariable Long id) throws AppointmentNotFoundException {
        return appointmentService.getById(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteAppointment(@PathVariable Long id) {
        String res = appointmentService.delete(id);
        return ResponseEntity.ok(Collections.singletonMap("message", res));
    }

    @PutMapping("/status")
    public ResponseEntity<Map<String, String>> editStatus(@RequestBody Appointment appointment)
            throws AppointmentNotFoundException, AvailabilityNotFoundException {
        String res = appointmentService.editStatus(appointment);
        return ResponseEntity.ok(Collections.singletonMap("message", res));
    }

}
