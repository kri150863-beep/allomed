package com.api.allomed.services.interfaces;

import java.util.List;
import java.util.Optional;

import com.api.allomed.entities.Speciality;
import com.api.allomed.enums.SpecialityEnum;
import com.api.allomed.exceptions.roles.SpecialityNotFoundException;

public interface SpecialityService {
    
    List<Speciality> findAllSpeciality();
    Optional<Speciality> findByName(SpecialityEnum name) throws SpecialityNotFoundException;
    // Speciality findById(Long id) throws SpecialityNotFoundException;
    Speciality createSpeciality(SpecialityEnum name);
    // seed the Specialitys
    void init_speciality();
}