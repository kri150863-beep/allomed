package com.api.allomed.mappers;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.api.allomed.dtos.LocationDTO;
import com.api.allomed.entities.Location;

@Component
public class LocationMapper {
    
    // convert Location to LocationDTO
    public LocationDTO fromLocationToLocationDTO(Location location) {

        LocationDTO locationDTO = new LocationDTO();
        BeanUtils.copyProperties(location, locationDTO);
        return locationDTO;
    }

    // convert LocationDTO to Location
    public Location fromLocationDTOToLocation(LocationDTO locationDTO) {
        
        Location location = new Location();
        BeanUtils.copyProperties(locationDTO, location);
        return location;
    }
}
