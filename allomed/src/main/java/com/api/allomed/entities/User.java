package com.api.allomed.entities;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import com.api.allomed.enums.GenderEnum;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;
    private String lastName;

    @Enumerated(EnumType.STRING) // Store the enum as a STRING in the DB
    @Column(nullable = false)
    private GenderEnum gender;
    
    private LocalDate birthdate;

    @Column(unique = true, nullable = false)
    private String email;
    @Column(unique = true, nullable = false)
    private String username;
    private String password;

    private Boolean enabled;
    private String phone;

    @Column(columnDefinition = "TEXT")
    private String bio;

    private String address;
    private String area;
    private String city;
    private String country;
    private String state;
    private String postcode;

    @Column(unique = true)
    private String codeUHID;

    @CreatedDate
    private Date createdAt;
    @LastModifiedDate
    private Date updatedAt;

    @ManyToOne(cascade = CascadeType.REMOVE) // A user can have only ONE role at a time
    @JoinColumn(name = "role_id", nullable = false) // Foreign key to Role
    private Role role;

    // Many-to-many relationship with specialties (for doctors)
    @ManyToOne(cascade = CascadeType.REMOVE)
    @JoinColumn(name = "speciality_id")
    private Speciality speciality;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<FileProfile> fileProfile;

}
