package com.api.allomed.services.interfaces;

import java.util.List;

import com.api.allomed.dtos.AvailabilityDTO;
import com.api.allomed.entities.Availability;
import com.api.allomed.entities.Currency;
import com.api.allomed.exceptions.AvailabilityNotFoundException;
import com.api.allomed.exceptions.AvailabilitySlotAlreadyExists;
import com.api.allomed.exceptions.DayNotFoundException;
import com.api.allomed.exceptions.LocationNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;

public interface AvailabilityService {
    
    List<AvailabilityDTO> getAvailabilitysLocationDay(Long locationId, Long dayId) throws UserNotFoundException, DayNotFoundException;

    List<AvailabilityDTO> getAvailabilitysLocationDayName(Long locationId, String dayName) throws UserNotFoundException, DayNotFoundException;

    AvailabilityDTO getById(Long id) throws AvailabilityNotFoundException;

    AvailabilityDTO create(Availability availability) throws LocationNotFoundException, DayNotFoundException, AvailabilitySlotAlreadyExists;

    AvailabilityDTO udpate(Availability availability) throws LocationNotFoundException, DayNotFoundException, AvailabilitySlotAlreadyExists;

    String delete(Long id);

    List<Currency> getCurrencies();

}
