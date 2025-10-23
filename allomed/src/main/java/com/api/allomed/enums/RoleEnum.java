package com.api.allomed.enums;

import lombok.Getter;

@Getter
public enum RoleEnum {

    ADMIN("Administrator", "Manages the overall system and users"),
    DOCTOR("Doctor", "Provides medical consultation and treatment"),
    SECRETARY("Secretary", "Manages schedules and administrative tasks"),
    AGENT("Agent", "Assists patients and coordinates administrative operations"),
    PATIENT("Patient", "Receives medical care and manages appointments"),
    BUSINESS("Business", "Handles business-related functions and reporting");

    private final String displayName;
    private final String description;

    RoleEnum(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

}
