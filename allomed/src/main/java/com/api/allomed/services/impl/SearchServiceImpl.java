package com.api.allomed.services.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.api.allomed.dtos.search.MedicalDTO;
import com.api.allomed.dtos.search.SearchRequest;
import com.api.allomed.entities.Speciality;
import com.api.allomed.entities.User;
import com.api.allomed.mappers.MedicalMapper;
import com.api.allomed.repository.SpecialityRepository;
import com.api.allomed.repository.UserRepository;
import com.api.allomed.services.interfaces.SearchService;

@Service
public class SearchServiceImpl implements SearchService {

    private final UserRepository userRepository;

    private final SpecialityRepository specialityRepository;

    private final MedicalMapper medicalMapper;

    public SearchServiceImpl(UserRepository userRepository, SpecialityRepository specialityRepository, MedicalMapper medicalMapper) {
        this.userRepository = userRepository;
        this.specialityRepository = specialityRepository;
        this.medicalMapper = medicalMapper;
    }

    @Override
    public List<MedicalDTO> searchMedical(SearchRequest request) {

        List<User> res = userRepository.searchMedical(request.getUserEmail(),
                request.getQuery(), request.getLocation(), request.getSpeciality());
        // List<User> res = userRepository.searchMedicalDoctors(request.getUserEmail(), request.getSpeciality(), request.getQuery());

        return res.stream()
                .map(medicalMapper::fromUserToMedicalDTO)
                .toList();
    }

    @Override
    public List<Speciality> allSpecialities() {
        return specialityRepository.findAll();
    }
}
