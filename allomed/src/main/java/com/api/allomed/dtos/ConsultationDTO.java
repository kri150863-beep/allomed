package com.api.allomed.dtos;

import java.time.LocalDateTime;
import java.util.Date;

import com.api.allomed.enums.PaymentStatus;

import lombok.Data;

@Data
public class ConsultationDTO {
    
    private Long id;
    private String medicalHistory; // Liste sous forme de texte (ex: JSON, séparé par des virgules)
    private String allergies;
    private String ongoingTreatments;

    private LocalDateTime consultationDate;
    private String symptoms;
    private String performedExaminations;
    private String diagnosis;
    private String medicalPrescription;
    private String recommendations;

    private LocalDateTime nextAppointmentDate;
    private String consultationSummary;
    private PaymentStatus paymentStatus;

    private AppointmentDTO appointment;

    private Date createdAt;
    private Date updatedAt;

}
