package com.api.allomed.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.allomed.dtos.ConsultationDTO;
import com.api.allomed.entities.Consultation;
import com.api.allomed.services.interfaces.ConsultationService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/consultation")
public class ConsultationRestController {
    
    private final ConsultationService consultationService;

    public ConsultationRestController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    @PostMapping
    public ConsultationDTO addConsultation(@RequestBody Consultation consultation) {
        return consultationService.create(consultation);
    }

    @GetMapping("/{id}")
    public ConsultationDTO getConsultationById(@PathVariable Long id) {
        return consultationService.getById(id);
    }

    @GetMapping("/all/{appointmentId}")
    public ConsultationDTO getConsultationByAppointment(@PathVariable Long appointmentId) {
        return consultationService.getByAppointment(appointmentId);
    }

    @PutMapping
    public ConsultationDTO editConsultation(@RequestBody Consultation consultation) {
        return consultationService.edit(consultation);
    }
        
}
