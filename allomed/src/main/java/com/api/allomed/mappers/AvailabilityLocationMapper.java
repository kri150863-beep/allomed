package com.api.allomed.mappers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.api.allomed.dtos.AvailabilityDTO;
import com.api.allomed.dtos.AvailabilityLandingDTO;
import com.api.allomed.dtos.AvailabilityLocationDTO;
import com.api.allomed.dtos.LocationDTO;
import com.api.allomed.exceptions.DayNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.services.interfaces.AvailabilityService;

@Component
public class AvailabilityLocationMapper {

    private final AvailabilityService availabilityService;

    public AvailabilityLocationMapper(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    public AvailabilityLocationDTO toAvailabilityLocationDTO(LocationDTO loc) {

        AvailabilityLocationDTO avlocDTO = new AvailabilityLocationDTO();
        avlocDTO.setLocation(loc);
        // Handle the 'days' separately
        avlocDTO.setDays(fetchDaysMap(loc));
        return avlocDTO;
    }

    private Map<String, List<AvailabilityLandingDTO>> fetchDaysMap(LocationDTO loc) {
        Map<String, List<AvailabilityLandingDTO>> daysMap = new HashMap<>();

        loc.getDays().forEach((dayName, isActive) -> {
            if (isActive) {
                try {
                    List<AvailabilityDTO> availabilities = availabilityService
                            .getAvailabilitysLocationDayName(loc.getId(), dayName);
                    // Map AvailabilityDTO → AvailabilityLandingDTO
                    List<AvailabilityLandingDTO> landingDTOs = availabilities.stream()
                            .map(this::toLandingDTO)
                            .toList();
                    daysMap.put(dayName, landingDTOs);
                } catch (UserNotFoundException | DayNotFoundException e) {
                    showError("Error fetching availability for location {} on day {}: {}",
                            loc.getId(), dayName, e.getMessage());
                }
            }
        });
        return daysMap;
    }

    private AvailabilityLandingDTO toLandingDTO(AvailabilityDTO av) {
        AvailabilityLandingDTO dto = new AvailabilityLandingDTO();
        BeanUtils.copyProperties(av, dto); // Copy all matching fields automatically
        return dto;
    }

    private void showError(String template, Object... args) {
        System.err.println(template.replace("{}", "%s").formatted(args));
    }
}
