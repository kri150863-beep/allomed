package com.api.allomed.services.interfaces;

import java.util.List;

import com.api.allomed.entities.Day;

public interface DayService {
    
    List<Day> findAll();
    // seed the Days
    void init_days();
}
