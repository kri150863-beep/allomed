package com.api.allomed.entities;

import java.util.Date;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import com.api.allomed.enums.StatutDoctorSecretaryEnum;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DoctorSecretary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING) // Store the enum as a STRING in the DB
    private StatutDoctorSecretaryEnum status;

    @CreatedDate
    private Date createdAt;
    @LastModifiedDate
    private Date updatedAt;

    @ManyToOne(cascade = CascadeType.REMOVE) // A user can have only ONE role at a time
    @JoinColumn(name = "doctor_id", nullable = false) // Foreign key to Role
    private User doctor;

    @ManyToOne(cascade = CascadeType.REMOVE) // A user can have only ONE role at a time
    @JoinColumn(name = "secretary_id", nullable = false) // Foreign key to Role
    private User secretary;
}
