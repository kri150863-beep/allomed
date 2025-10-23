package com.api.allomed.services.impl;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.api.allomed.helpers.Showlog;
import org.springframework.stereotype.Service;

import com.api.allomed.dtos.LocationDTO;
import com.api.allomed.entities.Day;
import com.api.allomed.entities.Location;
import com.api.allomed.entities.User;
import com.api.allomed.exceptions.LocationNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.mappers.LocationMapper;
import com.api.allomed.repository.AvailabilityRepository;
import com.api.allomed.repository.DayRepository;
import com.api.allomed.repository.LocationRepository;
import com.api.allomed.repository.UserRepository;
import com.api.allomed.services.interfaces.LocationService;

import jakarta.persistence.EntityNotFoundException;

@Service
public class LocationServiceImpl implements LocationService {

    private final LocationRepository locationRepository;

    private final UserRepository userRepository;

    private final LocationMapper locationMapper;

    private final AvailabilityRepository availabilityRepository;

    private final DayRepository dayRepository;

    public LocationServiceImpl(LocationRepository locationRepository, UserRepository userRepository, LocationMapper locationMapper, AvailabilityRepository availabilityRepository, DayRepository dayRepository) {
        this.locationRepository = locationRepository;
        this.userRepository = userRepository;
        this.locationMapper = locationMapper;
        this.availabilityRepository = availabilityRepository;
        this.dayRepository = dayRepository;
    }

    @Override
    public List<LocationDTO> getLocationsUser(Long userId) throws UserNotFoundException {

        showlog("Fetching user with ID '{}'.", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    showError("User with ID '{}' not found.", userId);
                    return new UserNotFoundException("User not found");
                });

        showlog("Fetching location records for user with ID '{}'.", userId);
        List<Location> locations = locationRepository.findByUserOrderByIdDesc(user);

        if (locations.isEmpty()) {
            showWarning(userId);
        }

        List<Day> days = dayRepository.findAll();
        List<LocationDTO> locationDTOs = locations.stream()
                .map(loc -> {
                    LocationDTO locDTO = locationMapper.fromLocationToLocationDTO(loc);
                    // Convert days into a map using streams
                    Map<String, Boolean> daysMap = days.stream()
                            .collect(Collectors.toMap(
                                    day -> day.getName().name(), // Convert DaysEnum to String
                                    day -> !availabilityRepository.findByLocationAndDayOrderByIdDesc(loc, day)
                                            .isEmpty()));
                    locDTO.setDays(daysMap);
                    return locDTO;
                })
                .collect(Collectors.toList());

        showlog("Mapped {} location records to LocationDTOs for user with ID '{}'.", locationDTOs.size(), userId);
        return locationDTOs;
    }

    @Override
    public LocationDTO getById(Long id) throws LocationNotFoundException {

        showlog("Fetching location with ID '{}'.", id);
        Location location = locationRepository.findById(id)
                .orElseThrow(() -> {
                    showError("Location with ID '{}' not found.", id);
                    return new LocationNotFoundException("Location not found");
                });

        showlog("Mapped location with ID '{}' to LocationDTO.", id);
        return locationMapper.fromLocationToLocationDTO(location);
    }

    @Override
    public LocationDTO create(Location location) {

        showlog("Attempting to save location with ID '{}'.", location.getId());
        location.setCreatedAt(new Date());
        location.setUpdatedAt(new Date());
        locationRepository.save(location);

        showlog("Successfully saved location with ID '{}'.", location.getId());
        LocationDTO locationDTO = locationMapper.fromLocationToLocationDTO(location);

        showlog("Mapped location with ID '{}' to LocationDTO.", location.getId());
        return locationDTO;
    }

    @Override
    public LocationDTO udpate(Location location) throws UserNotFoundException {

        showlog("Attempting to save user with ID '{}'.", location.getUser().getId());
        userRepository.findById(location.getUser().getId())
                .orElseThrow(() -> {
                    showError("User with ID '{}' not found.", location.getUser().getId());
                    return new UserNotFoundException("User not found");
                });

        // Fetch existing Location from the database
        Location existingLocation = locationRepository.findById(location.getId())
                .orElseThrow(() -> new EntityNotFoundException("Location not found"));
        showlog("Attempting to save location with ID '{}'.", location.getId());

        // Preserve existing availabilities if not updated
        if (location.getAvailabilities() == null || location.getAvailabilities().isEmpty()) {
            location.setAvailabilities(existingLocation.getAvailabilities());
        }

        location.setUpdatedAt(new Date());
        locationRepository.save(location);

        showlog("Successfully saved location with ID '{}'.", location.getId());
        LocationDTO locationDTO = locationMapper.fromLocationToLocationDTO(location);

        showlog("Mapped location with ID '{}' to LocationDTO.", location.getId());
        return locationDTO;
    }

    @Override
    public String delete(Long id) {

        showlog("Attempting to delete location with ID '{}'.", id);
        locationRepository.findById(id)
                .orElseThrow(() -> {
                    showlog("Location with ID '{}' not found for deletion.", id);
                    return new LocationNotFoundException("Location not found");
                });

        locationRepository.deleteById(id);
        showlog("Successfully deleted location with ID '{}'.", id);
        return "Location deleted successfully";
    }

    private void showlog(String message, Object... args) {
        Showlog.show(LocationServiceImpl.class, message, args);
    }

    private void showError(String message, Object... args) {
        Showlog.show(LocationServiceImpl.class, message, args);
    }

    private void showWarning(Object... args) {
        Showlog.show(LocationServiceImpl.class, "No location records found for user with ID '{}'.", args);
    }
}
