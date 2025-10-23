package com.api.allomed.entities;

import java.util.Date;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import com.api.allomed.enums.SpecialityEnum;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity representing medical specialties in the allomed system.
 * This entity stores the available medical specialties that can be assigned to
 * doctors.
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Speciality {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING) // Store the enum as a STRING in the DB
    @Column(unique = true, nullable = false)
    private SpecialityEnum name; // The speciality enum value

    @Column(nullable = false)
    private String displayName; // Human-readable name

    @Column(columnDefinition = "TEXT")
    private String description; // Description of the speciality

    @Column(columnDefinition = "TEXT")
    private String icon; // Icons of the speciality

    @CreatedDate
    private Date createdAt;
    @LastModifiedDate
    private Date updatedAt;

    /**
     * Constructor with SpecialityEnum
     * 
     * @param specialityEnum The speciality enum to create entity from
     */
    public Speciality(SpecialityEnum specialityEnum) {
        this.name = specialityEnum;
        this.displayName = specialityEnum.getDisplayName();
        this.description = specialityEnum.getDescription();
        this.icon = specialityEnum.getIcon();
    }

}
