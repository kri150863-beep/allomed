package com.api.allomed.dtos;

import java.time.LocalDate;
import java.util.List;

import com.api.allomed.entities.FileProfile;
import com.api.allomed.entities.Role;
import com.api.allomed.enums.GenderEnum;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class SecretaryDTO {
    
    private String firstName;
    private String lastName;

    private GenderEnum gender;
    private LocalDate birthdate;

    private String email;
    private String username;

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
    private List<FileProfile> fileProfile;
}
