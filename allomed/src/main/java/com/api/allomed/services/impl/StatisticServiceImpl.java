package com.api.allomed.services.impl;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.api.allomed.dtos.AppointmentDTO;
import com.api.allomed.dtos.statistic.StatAppointmentsDTO;
import com.api.allomed.dtos.statistic.StatGenderDTO;
import com.api.allomed.dtos.statistic.StatTotalPatientsDTO;
import com.api.allomed.enums.GenderEnum;
import com.api.allomed.services.interfaces.AppointmentService;
import com.api.allomed.services.interfaces.StatisticService;

@Service
public class StatisticServiceImpl implements StatisticService {

    private final AppointmentService appointmentService;

    public StatisticServiceImpl(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @Override
    public StatAppointmentsDTO getAppointments(Long userID, String role) {
        List<AppointmentDTO> appointments = getFilteredAppointments(userID, role, Collections.emptySet(), false);
        LocalDate today = LocalDate.now();
        Long app_total = (long) appointments.size();
        Long app_today = countAppointmentsOnDate(appointments, today);
        Long app_new = countFutureAppointments(appointments, today);

        return new StatAppointmentsDTO(app_today, app_new, app_total);
    }

    @Override
    public StatTotalPatientsDTO getTotalPatients(Long userID, String role) {
        Set<String> excludedStatuses = Set.of("PENDING", "REJECTED", "CANCELED");
        List<AppointmentDTO> appointments = getFilteredAppointments(userID, role, excludedStatuses, true);
        LocalDate today = LocalDate.now();

        Long total_patients = (long) appointments.size();
        Long new_patients = countAppointmentsOnOrAfterDate(appointments, today);
        Long old_patients = countAppointmentsBeforeDate(appointments, today);

        return new StatTotalPatientsDTO(total_patients, new_patients, old_patients);
    }

    // Common helper methods
    private List<AppointmentDTO> getFilteredAppointments(Long userID, String role,
                                                         Set<String> excludedStatuses,
                                                         boolean trackUniquePatients) {
        List<AppointmentDTO> appointments;
        Set<Long> uniqueApplicantIds = trackUniquePatients ? new HashSet<>() : null;

        if (role.equals("secretary")) {
            appointments = appointmentService.getSecretaryAppointments(userID);
        } else {
            appointments = appointmentService.getAppointmentsUser(userID);
        }

        return appointments.stream()
                .filter(a -> excludedStatuses.isEmpty() || !excludedStatuses.contains(a.getStatusAppointment()))
                .filter(a -> !trackUniquePatients || uniqueApplicantIds.add(a.getApplicant().getId()))
                .collect(Collectors.toList());
    }

    private long countAppointmentsOnDate(List<AppointmentDTO> appointments, LocalDate date) {
        return appointments.stream()
                .filter(a -> toLocalDate(a.getStartTime()).equals(date))
                .count();
    }

    private long countAppointmentsOnOrAfterDate(List<AppointmentDTO> appointments, LocalDate date) {
        return appointments.stream()
                .filter(a -> !toLocalDate(a.getStartTime()).isBefore(date))
                .count();
    }

    private long countAppointmentsBeforeDate(List<AppointmentDTO> appointments, LocalDate date) {
        return appointments.stream()
                .filter(a -> toLocalDate(a.getStartTime()).isBefore(date))
                .count();
    }

    private long countFutureAppointments(List<AppointmentDTO> appointments, LocalDate date) {
        return appointments.stream()
                .filter(a -> !toLocalDate(a.getStartTime()).isBefore(date.plusDays(1)))
                .count();
    }

    @Override
    public StatGenderDTO getStatGenders(Long userID, String role) {

        List<AppointmentDTO> appointments;

        Set<String> excludedStatuses = Set.of("PENDING", "REJECTED", "CANCELED");
        Set<Long> uniqueApplicantIds = new HashSet<>();

        if (role.equals("secretary")) {
            appointments = appointmentService.getSecretaryAppointments(userID).stream()
                    .filter(a -> !excludedStatuses.contains(a.getStatusAppointment()))
                    .filter(a -> uniqueApplicantIds.add(a.getApplicant().getId()))
                    .collect(Collectors.toList());
        } else {
            appointments = appointmentService.getAppointmentsUser(userID).stream()
                    .filter(a -> !excludedStatuses.contains(a.getStatusAppointment()))
                    .filter(a -> uniqueApplicantIds.add(a.getApplicant().getId()))
                    .collect(Collectors.toList());
        }

        Long male_patients = appointments.stream()
                .filter(a -> a.getApplicant().getGender().equals(GenderEnum.MALE))
                .filter(a -> !(calculateAge(a.getApplicant().getBirthdate()) < 12))
                .count();

        Long female_patients = appointments.stream()
                .filter(a -> a.getApplicant().getGender().equals(GenderEnum.FEMALE))
                .filter(a -> !(calculateAge(a.getApplicant().getBirthdate()) < 12))
                .count();

        Long child_patients = appointments.stream()
                .filter(a -> calculateAge(a.getApplicant().getBirthdate()) < 12)
                .count();

        return new StatGenderDTO(male_patients, female_patients, child_patients);
    }

    public static int calculateAge(LocalDate birthDate) {
        if (birthDate == null) {
            throw new IllegalArgumentException("Birth date cannot be null");
        }
        return Period.between(birthDate, LocalDate.now()).getYears();
    }

    private static LocalDate toLocalDate(Date date) {
        return date.toInstant()
                .atZone(ZoneId.systemDefault()) // adjust this if you're dealing with UTC
                .toLocalDate();
    }

}
