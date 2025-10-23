package com.api.allomed.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.api.allomed.entities.Day;
import com.api.allomed.enums.DaysEnum;

public interface DayRepository extends JpaRepository<Day, Long> {
    
    boolean existsByName(DaysEnum name);
    Optional<Day> findByName(DaysEnum name);
}
