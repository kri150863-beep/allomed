package com.api.allomed.services.impl;

import java.util.Date;
import java.util.List;

import com.api.allomed.helpers.Showlog;
import org.springframework.stereotype.Service;

import com.api.allomed.dtos.AvailabilityDTO;
import com.api.allomed.entities.Availability;
import com.api.allomed.entities.Currency;
import com.api.allomed.entities.Day;
import com.api.allomed.entities.Location;
import com.api.allomed.enums.DaysEnum;
import com.api.allomed.exceptions.AvailabilityNotFoundException;
import com.api.allomed.exceptions.AvailabilitySlotAlreadyExists;
import com.api.allomed.exceptions.DayNotFoundException;
import com.api.allomed.exceptions.LocationNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.mappers.AvailabilityMapper;
import com.api.allomed.repository.AvailabilityRepository;
import com.api.allomed.repository.DayRepository;
import com.api.allomed.repository.LocationRepository;
import com.api.allomed.services.interfaces.AvailabilityService;
import com.api.allomed.services.interfaces.CurrencyService;

@Service
public class AvailabilityServiceImpl implements AvailabilityService {

    private final AvailabilityRepository availabilityRepository;

    private final CurrencyService currencyService;

    private final LocationRepository locationRepository;

    private final DayRepository dayRepository;

    private final AvailabilityMapper availabilityMapper;

    public AvailabilityServiceImpl(AvailabilityRepository availabilityRepository, CurrencyService currencyService,
            LocationRepository locationRepository, DayRepository dayRepository, AvailabilityMapper availabilityMapper) {
        this.availabilityRepository = availabilityRepository;
        this.currencyService = currencyService;
        this.locationRepository = locationRepository;
        this.dayRepository = dayRepository;
        this.availabilityMapper = availabilityMapper;
    }

    @Override
    public List<AvailabilityDTO> getAvailabilitysLocationDay(Long locationId, Long dayId)
            throws LocationNotFoundException, DayNotFoundException {

        Day day = dayRepository.findById(dayId)
                .orElseThrow(() -> {
                    showError("Day with ID '{}' not found.", dayId);
                    return new DayNotFoundException("Day not found");
                });

        return fetchAvailabilities(locationId, day);
    }

    @Override
    public List<AvailabilityDTO> getAvailabilitysLocationDayName(Long locationId, String dayName)
            throws LocationNotFoundException, DayNotFoundException {

        Day day = dayRepository.findByName(DaysEnum.valueOf(dayName.toUpperCase()))
                .orElseThrow(() -> {
                    showError("Day with name '{}' not found.", dayName);
                    return new DayNotFoundException("Day not found");
                });

        return fetchAvailabilities(locationId, day);
    }

    @Override
    public AvailabilityDTO getById(Long id) throws AvailabilityNotFoundException {

        showlog("Fetching availability with ID '{}'.", id);
        Availability availability = availabilityRepository.findById(id)
                .orElseThrow(() -> {
                    showError("Availability with ID '{}' not found.", id);
                    return new AvailabilityNotFoundException("Availability not found");
                });

        showlog("Successfully fetched availability with ID '{}'.", id);
        return availabilityMapper.fromAvailabilityToAvailabilityDTO(availability);
    }

    @Override
    public AvailabilityDTO create(Availability availability)
            throws LocationNotFoundException, DayNotFoundException, AvailabilitySlotAlreadyExists {

        showlog("Fetching availability with ID '{}'.", availability.getLocation().getId());
        locationRepository.findById(availability.getLocation().getId())
                .orElseThrow(() -> {
                    showError("Location with ID '{}' not found.", availability.getLocation().getId());
                    return new UserNotFoundException("Location not found");
                });

        showlog("Fetching day with ID '{}'.", availability.getDay().getId());
        dayRepository.findById(availability.getDay().getId())
                .orElseThrow(() -> {
                    showError("Day with ID '{}' not found.", availability.getDay().getId());
                    return new UserNotFoundException("Day not found");
                });

        boolean isSlotTaken = check(availability);
        if (isSlotTaken) {
            throw new AvailabilitySlotAlreadyExists("This time slot is already taken.");
        }

        showlog("Saving availability with ID '{}'.", availability.getId());
        availability.setCreatedAt(new Date());
        availability.setUpdatedAt(new Date());
        availabilityRepository.save(availability);
        showlog("Mapped availability with ID '{}' to AvailabilityDTO.", availability.getId());

        return availabilityMapper.fromAvailabilityToAvailabilityDTO(availability);
    }

    @Override
    public AvailabilityDTO udpate(Availability availability)
            throws LocationNotFoundException, DayNotFoundException, AvailabilitySlotAlreadyExists {

        showlog("Fetching location with ID '{}'.", availability.getLocation().getId());
        locationRepository.findById(availability.getLocation().getId())
                .orElseThrow(() -> {
                    showlog("Location with ID '{}' not found.", availability.getLocation().getId());
                    return new UserNotFoundException("Location not found");
                });

        showlog("Fetching day with ID '{}'.", availability.getDay().getId());
        dayRepository.findById(availability.getDay().getId())
                .orElseThrow(() -> {
                    showlog("Day with ID '{}' not found.", availability.getDay().getId());
                    return new UserNotFoundException("Day not found");
                });

        boolean isSlotTaken = check(availability);
        if (isSlotTaken) {
            throw new AvailabilitySlotAlreadyExists("This time slot is already taken.");
        }

        showlog("Saving availability with ID '{}'.", availability.getId());
        availability.setUpdatedAt(new Date());
        availabilityRepository.save(availability);
        showlog("Availability with ID '{}' updated successfully.", availability.getId());

        return availabilityMapper.fromAvailabilityToAvailabilityDTO(availability);
    }

    @Override
    public String delete(Long id) {

        showlog("Attempting to delete availability with ID '{}'.", id);
        availabilityRepository.deleteById(id);
        showlog("Availability with ID '{}' deleted successfully.", id);

        return "Availability deleted successfully";
    }

    @Override
    public List<Currency> getCurrencies() {
        showlog("Fetching all currencies.");
        return currencyService.findAll();
    }

    public boolean check(Availability availability)
            throws LocationNotFoundException, DayNotFoundException, AvailabilitySlotAlreadyExists {

        return availabilityRepository.existsConflictingAvailability(
                availability.getLocation(), availability.getDay(),
                availability.getStartTime(), availability.getEndTime(),
                availability.getId());
    }

    private void showlog(String message, Object... args) {
        Showlog.show(AppointmentServiceImpl.class, message, args);
    }

    private void showError(String message, Object... args) {
        Showlog.error(AppointmentServiceImpl.class, message, args);
    }

    private void showWarn(Object... args) {
        Showlog.warning(AppointmentServiceImpl.class, "No availabilities found for location '{}' on day '{}'.", args);
    }

    private List<AvailabilityDTO> fetchAvailabilities(Long locationId, Day day)
            throws LocationNotFoundException {

        showlog("Fetching location with ID '{}'.", locationId);
        Location location = locationRepository.findById(locationId)
                .orElseThrow(() -> {
                    showError("Location with ID '{}' not found.", locationId);
                    return new LocationNotFoundException("Location not found");
                });

        showlog("Fetching availabilities for location '{}' on day '{}'.", location.getName(), day.getName());
        List<Availability> availabilities = availabilityRepository.findByLocationAndDayOrderByIdDesc(location, day);

        if (availabilities.isEmpty()) {
            showWarn(location.getName(), day.getName());
        }

        List<AvailabilityDTO> availabilityDTOs = availabilities.stream()
                .map(availabilityMapper::fromAvailabilityToAvailabilityDTO)
                .toList();

        showlog("Mapped {} availabilities to AvailabilityDTOs.", availabilityDTOs.size());

        return availabilityDTOs;
    }

}
