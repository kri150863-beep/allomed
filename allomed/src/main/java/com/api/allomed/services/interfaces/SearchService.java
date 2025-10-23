package com.api.allomed.services.interfaces;

import java.util.List;

import com.api.allomed.dtos.search.MedicalDTO;
import com.api.allomed.dtos.search.SearchRequest;
import com.api.allomed.entities.Speciality;

public interface SearchService {
    
    List<MedicalDTO> searchMedical(SearchRequest request);

    List<Speciality> allSpecialities();
}
