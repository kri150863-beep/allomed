package com.api.allomed.mappers;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.api.allomed.dtos.AvailabilityDTO;
import com.api.allomed.entities.Availability;

@Component
public class AvailabilityMapper {

    private final LocationMapper locationMapper;

    public AvailabilityMapper(LocationMapper locationMapper) {
        this.locationMapper = locationMapper;
    }

    // Convert Availability to AvailabilityDTO
    public AvailabilityDTO fromAvailabilityToAvailabilityDTO(Availability availability) {

        AvailabilityDTO availabilityDTO = new AvailabilityDTO();
        BeanUtils.copyProperties(availability, availabilityDTO);

        // Convert and set nested Location object
        if (availability.getLocation() != null) {
            availabilityDTO.setLocation(locationMapper.fromLocationToLocationDTO(availability.getLocation()));
        }

        return availabilityDTO;
    }
}
