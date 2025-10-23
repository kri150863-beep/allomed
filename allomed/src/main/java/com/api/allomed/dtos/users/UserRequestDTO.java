package com.api.allomed.dtos.users;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import com.api.allomed.entities.FileProfile;
import com.api.allomed.entities.Role;
import com.api.allomed.entities.Speciality;
import com.api.allomed.enums.GenderEnum;

import lombok.Data;

@Data
public class UserRequestDTO {
    
    private Long id;
    
    private String firstName;
    private String lastName;
    private GenderEnum gender;
    private LocalDate birthdate;

    private String email;
    private String username;
    private String codeUHID;
    
    private Boolean enabled;
    private String phone;
    private String bio;

    private String address;
    private String area;
    private String city;
    private String country;
    private String state;
    private String postcode;

    private Role role;
    private Speciality speciality;
    private List<FileProfile> fileProfile;
    
    private Date createdAt;
    private Date updatedAt;
    
}
