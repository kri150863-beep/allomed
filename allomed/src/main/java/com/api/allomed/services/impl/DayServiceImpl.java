package com.api.allomed.services.impl;

import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;

import com.api.allomed.entities.Day;
import com.api.allomed.enums.DaysEnum;
import com.api.allomed.repository.DayRepository;
import com.api.allomed.services.interfaces.DayService;

@Service
public class DayServiceImpl implements DayService {
    
    final
    DayRepository DayRepository;

    public DayServiceImpl(DayRepository DayRepository) {
        this.DayRepository = DayRepository;
    }

    @Override
    public void init_days() {
        for (DaysEnum DayEnum : DaysEnum.values()) {
            if (!DayRepository.existsByName(DayEnum)) {
                Day Day = new Day(DayEnum);
                Day.setCreatedAt(new Date());
                Day.setUpdatedAt(new Date());
                DayRepository.save(Day);    
            }
        }

    }

    @Override
    public List<Day> findAll() {
        return DayRepository.findAll();
    }

}
