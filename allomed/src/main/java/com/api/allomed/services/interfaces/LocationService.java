package com.api.allomed.services.interfaces;

import java.util.List;

import com.api.allomed.dtos.LocationDTO;
import com.api.allomed.entities.Location;
import com.api.allomed.exceptions.LocationNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;

public interface LocationService {
    
    List<LocationDTO> getLocationsUser(Long userId) throws UserNotFoundException;

    LocationDTO getById(Long id) throws LocationNotFoundException;

    LocationDTO create(Location location);

    LocationDTO udpate(Location location) throws UserNotFoundException;

    String delete(Long id);
}
