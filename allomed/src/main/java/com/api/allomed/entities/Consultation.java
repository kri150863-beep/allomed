package com.api.allomed.entities;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import com.api.allomed.enums.PaymentStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Consultation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String medicalHistory; // 1 Liste sous forme de texte (ex: JSON, séparé par des virgules)

    @Column(columnDefinition = "TEXT")
    private String allergies; // 2

    @Column(columnDefinition = "TEXT")
    private String ongoingTreatments; // 3

    // Consultation details
    private LocalDateTime consultationDate; // 4

    @Column(columnDefinition = "TEXT")
    private String symptoms; // 6

    @Column(columnDefinition = "TEXT")
    private String performedExaminations; // 7

    @Column(columnDefinition = "TEXT")
    private String diagnosis;

    @Column(columnDefinition = "TEXT")
    private String medicalPrescription;

    @Column(columnDefinition = "TEXT")
    private String recommendations; // 10

    private LocalDateTime nextAppointmentDate; // 5

    @Column(columnDefinition = "TEXT")
    private String consultationSummary; // 11

    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;

    @OneToMany(mappedBy = "consultation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<FileConsultation> documents;

    @CreatedDate
    private Date createdAt;
    @LastModifiedDate
    private Date updatedAt;

    @ManyToOne
    @JoinColumn(name = "appointment_id")
    private Appointment appointment;

}
