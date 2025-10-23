package com.api.allomed.web;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.allomed.dtos.AvailabilityDTO;
import com.api.allomed.entities.Availability;
import com.api.allomed.entities.Currency;
import com.api.allomed.exceptions.AvailabilityNotFoundException;
import com.api.allomed.exceptions.AvailabilitySlotAlreadyExists;
import com.api.allomed.exceptions.DayNotFoundException;
import com.api.allomed.exceptions.LocationNotFoundException;
import com.api.allomed.services.interfaces.AvailabilityService;

@RestController
@RequestMapping("/availability")
public class AvailabilityRestController {

    private final AvailabilityService availabilityService;

    public AvailabilityRestController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @GetMapping("/all/{locationId}/name/{dayName}")
    public List<AvailabilityDTO> getAvailabilityByLocAndDayName(@PathVariable Long locationId, @PathVariable String dayName)
            throws LocationNotFoundException, DayNotFoundException {
        return availabilityService.getAvailabilitysLocationDayName(locationId, dayName);
    }

    @GetMapping("/all/{locationId}/{dayId}")
    public List<AvailabilityDTO> getAvailabilityByLocAndDayId(@PathVariable Long locationId, @PathVariable Long dayId)
            throws LocationNotFoundException, DayNotFoundException {
        return availabilityService.getAvailabilitysLocationDay(locationId, dayId);
    }

    @PostMapping
    public AvailabilityDTO creaAvailability(@RequestBody Availability availability)
            throws LocationNotFoundException, DayNotFoundException, AvailabilitySlotAlreadyExists {
        return availabilityService.create(availability);
    }

    @PutMapping
    public AvailabilityDTO updateAvailability(@RequestBody Availability availability)
            throws LocationNotFoundException, DayNotFoundException, AvailabilitySlotAlreadyExists {
        return availabilityService.udpate(availability);
    }

    @GetMapping("/{id}")
    public AvailabilityDTO getAvailability(@PathVariable Long id) throws AvailabilityNotFoundException {
        return availabilityService.getById(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteAvailability(@PathVariable Long id) {
        String res = availabilityService.delete(id);
        return ResponseEntity.ok(Collections.singletonMap("message", res));
    }

    @GetMapping("/currencies")
    public List<Currency> getCurrencies() {
        return availabilityService.getCurrencies();
    }

}
