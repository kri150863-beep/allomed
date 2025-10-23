package com.api.allomed.services.interfaces;

import com.api.allomed.dtos.statistic.StatAppointmentsDTO;
import com.api.allomed.dtos.statistic.StatGenderDTO;
import com.api.allomed.dtos.statistic.StatTotalPatientsDTO;

public interface StatisticService {

    StatAppointmentsDTO getAppointments(Long doctorID, String role);

    StatTotalPatientsDTO getTotalPatients(Long doctorID, String role);

    StatGenderDTO getStatGenders(Long doctorID, String role);

}
