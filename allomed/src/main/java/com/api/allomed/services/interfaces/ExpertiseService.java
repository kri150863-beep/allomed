package com.api.allomed.services.interfaces;

import java.util.List;

import com.api.allomed.dtos.ExpertiseDTO;
import com.api.allomed.entities.Expertise;

public interface ExpertiseService {

    List<ExpertiseDTO> findByUser(Long userId);

    ExpertiseDTO create(Expertise experience);

    String delete(Long id);
}
