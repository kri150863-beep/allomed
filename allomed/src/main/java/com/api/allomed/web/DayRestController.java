package com.api.allomed.web;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.allomed.entities.Day;
import com.api.allomed.services.interfaces.DayService;

@RestController
@RequestMapping("/day")
public class DayRestController {
    
    private final DayService DayService;

    public DayRestController(DayService DayService) {
        this.DayService = DayService;
    }

    @GetMapping("/all")
    public List<Day> all() {
        return DayService.findAll();
    }
}
