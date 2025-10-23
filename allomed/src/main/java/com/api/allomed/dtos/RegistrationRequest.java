package com.api.allomed.dtos;

import java.time.LocalDate;

import com.api.allomed.enums.RoleEnum;
import com.api.allomed.enums.SpecialityEnum;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a request for user registration.
 * Contains the necessary information for registering a new user, including the username, email, and password.
 */
@Data @AllArgsConstructor @NoArgsConstructor
public class RegistrationRequest {

    String username;
    String email;
    String password;
    String firstName;
    String lastName;
    String gender;
    Boolean enabled;
    LocalDate birthdate;
    RoleEnum role;
    SpecialityEnum speciality;
}
