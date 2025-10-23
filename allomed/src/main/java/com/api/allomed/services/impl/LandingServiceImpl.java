package com.api.allomed.services.impl;

import java.util.List;
import org.springframework.stereotype.Service;

import com.api.allomed.dtos.AvailabilityLocationDTO;
import com.api.allomed.dtos.InfoDTO;
import com.api.allomed.dtos.LocationDTO;
import com.api.allomed.exceptions.DayNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.helpers.Showlog;
import com.api.allomed.mappers.AvailabilityLocationMapper;
import com.api.allomed.services.interfaces.ConsultationService;
import com.api.allomed.services.interfaces.CountryService;
import com.api.allomed.services.interfaces.LandingService;
import com.api.allomed.services.interfaces.LocationService;
import com.api.allomed.services.interfaces.SpecialityService;
import com.api.allomed.services.interfaces.UserService;

@Service
public class LandingServiceImpl implements LandingService {

    private final LocationService locationService;
    private final AvailabilityLocationMapper availabilityMapper;

    private final UserService userService;
    private final CountryService countryService;
    private final SpecialityService specialityService;
    private final ConsultationService consultationService;

    public LandingServiceImpl(
            LocationService locationService, AvailabilityLocationMapper availabilityMapper,
            UserService userService, CountryService countryService,
            SpecialityService specialityService, ConsultationService consultationService) {
        this.locationService = locationService;
        this.availabilityMapper = availabilityMapper;
        this.userService = userService;
        this.countryService = countryService;
        this.specialityService = specialityService;
        this.consultationService = consultationService;
    }

    @Override
    public List<AvailabilityLocationDTO> getAvailabilityLocation(Long userId)
            throws UserNotFoundException, DayNotFoundException {

        List<LocationDTO> locationDTOs = locationService.getLocationsUser(userId);

        List<AvailabilityLocationDTO> availabilityLocationDTOs = locationDTOs.stream()
                .map(availabilityMapper::toAvailabilityLocationDTO)
                .toList();

        showlog("Mapped {} location records to availabilityLocationDTOs for user with ID '{}'.",
                availabilityLocationDTOs.size(), userId);
        return availabilityLocationDTOs;
    }

    private void showlog(String message, Object... args) {
        Showlog.show(LocationServiceImpl.class, message, args);
    }

    @Override
    public List<InfoDTO> getInfos() {

        long allDoctors = userService.findLandingDoctors(0, 10).getTotalElements();
        long allPatients = userService.findAllPatients(0, 10).getTotalElements();

        int allCountries = countryService.findAll().size();
        int allSpecialities = specialityService.findAllSpeciality().size();
        int allConsultations = consultationService.getConsultations().size();

        return List.of(
                new InfoDTO("ti-users", allDoctors, 0, "DOCTORS", "More than Hundreds of doctors available worldwide"),
                new InfoDTO("ti-heart-filled", allPatients, 0, "PATIENTS", "More than Hundreds trust our platform daily"),
                new InfoDTO("ti-message-filled", allConsultations, 0, "CONSULTATIONS", "Successful online consultations"),
                new InfoDTO("ti-stethoscope", allSpecialities, 0, "SPECIALITIES", "Covering many medical specialities"),
                new InfoDTO("ti-world", allCountries, 0, "COUNTRIES", "Our platform connects multiple countries")
        );
    }

}
