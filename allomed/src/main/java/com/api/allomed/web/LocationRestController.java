package com.api.allomed.web;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.allomed.dtos.LocationDTO;
import com.api.allomed.entities.Location;
import com.api.allomed.exceptions.LocationNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.services.interfaces.LocationService;

@RestController
@RequestMapping("/location")
@CrossOrigin
public class LocationRestController {

    private final LocationService locationService;

    public LocationRestController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping("/all/{userId}")
    public List<LocationDTO> getLocationByUser(@PathVariable Long userId) throws UserNotFoundException {
        return locationService.getLocationsUser(userId);
    }

    @PostMapping
    public LocationDTO creaLocation(@RequestBody Location location) {
        return locationService.create(location);
    }

    @PutMapping
    public LocationDTO updateLocation(@RequestBody Location location) throws UserNotFoundException {
        return locationService.udpate(location);
    }

    @GetMapping("/{id}")
    public LocationDTO getLocation(@PathVariable Long id) throws LocationNotFoundException {
        return locationService.getById(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteLocation(@PathVariable Long id) {
        String res = locationService.delete(id);
        return ResponseEntity.ok(Collections.singletonMap("message", res));
    }
}
