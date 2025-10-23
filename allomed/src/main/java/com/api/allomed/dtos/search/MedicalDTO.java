package com.api.allomed.dtos.search;

import com.api.allomed.entities.Role;
import com.api.allomed.entities.Speciality;

import lombok.Data;

@Data
public class MedicalDTO {

    private Long id;

    private String firstName;
    private String lastName;
    private String gender;

    private String email;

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

}
