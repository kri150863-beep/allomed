package com.api.allomed.services.impl;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.api.allomed.entities.Speciality;
import com.api.allomed.enums.SpecialityEnum;
import com.api.allomed.exceptions.roles.SpecialityNotFoundException;
import com.api.allomed.repository.SpecialityRepository;
import com.api.allomed.services.interfaces.SpecialityService;

@Service
public class SpecialityServiceImpl implements SpecialityService {

    final
    SpecialityRepository specialityRepository;

    private static final Logger logger = LoggerFactory.getLogger(SpecialityServiceImpl.class);

    public SpecialityServiceImpl(SpecialityRepository specialityRepository) {
        this.specialityRepository = specialityRepository;
    }

    @Override
    public void init_speciality() {
        for (SpecialityEnum specialityEnum : SpecialityEnum.values()) {
            if (!specialityRepository.existsByName(specialityEnum)) {
                Speciality speciality = new Speciality(specialityEnum);
                speciality.setCreatedAt(new Date());
                speciality.setUpdatedAt(new Date());
                specialityRepository.save(speciality);
            }
        }
    }

    @Override
    public List<Speciality> findAllSpeciality() {

        logger.info("Fetching all Specialities from the repository.");
        List<Speciality> speciality = specialityRepository.findAll();

        if (speciality.isEmpty()) {
            logger.warn("No Specialities found in the repository.");
        } else {
            logger.info("Retrieved {} Specialities from the repository.", speciality.size());
        }
        return speciality;
    }

    @Override
    public Optional<Speciality> findByName(SpecialityEnum name) throws SpecialityNotFoundException {
        return specialityRepository.findByName(name);
    }

    @Override
    public Speciality createSpeciality(SpecialityEnum name) {
        
        logger.info("Attempting to create a new Speciality with name '{}'.", name);
        Speciality newSpeciality = specialityRepository.save(new Speciality(name));

        logger.info("Successfully created and saved Speciality with name '{}'.", name);
        return newSpeciality;
    }
}
