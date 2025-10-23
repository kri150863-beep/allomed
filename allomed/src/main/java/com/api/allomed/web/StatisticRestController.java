package com.api.allomed.web;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.allomed.dtos.statistic.StatAppointmentsDTO;
import com.api.allomed.dtos.statistic.StatGenderDTO;
import com.api.allomed.dtos.statistic.StatTotalPatientsDTO;
import com.api.allomed.services.interfaces.StatisticService;

@RestController
@RequestMapping("/statistic")
@CrossOrigin
public class StatisticRestController {
    
    private final StatisticService statisticService;

    public StatisticRestController(StatisticService statisticService) {
        this.statisticService = statisticService;
    }

    @GetMapping("/appointments/{role}/{userID}")
    public StatAppointmentsDTO getAppointments(@PathVariable String role, @PathVariable Long userID) {
        role = role.toLowerCase();
        return statisticService.getAppointments(userID, role);
    }

    @GetMapping("/total_patient/{role}/{userID}")
    public StatTotalPatientsDTO getTotalPatients(@PathVariable String role, @PathVariable Long userID) {
        role = role.toLowerCase();
        return statisticService.getTotalPatients(userID, role);
    }

    @GetMapping("/genders/{role}/{userID}")
    public StatGenderDTO getStatGender(@PathVariable String role, @PathVariable Long userID) {
        role = role.toLowerCase();
        return statisticService.getStatGenders(userID, role);
    }
    
}
