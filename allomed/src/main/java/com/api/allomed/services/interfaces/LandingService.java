package com.api.allomed.services.interfaces;

import java.util.List;

import com.api.allomed.dtos.AvailabilityLocationDTO;
import com.api.allomed.dtos.InfoDTO;
import com.api.allomed.exceptions.DayNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;

public interface LandingService {
    
    List<AvailabilityLocationDTO> getAvailabilityLocation(Long userId) throws UserNotFoundException, DayNotFoundException;
    List<InfoDTO> getInfos();
}
