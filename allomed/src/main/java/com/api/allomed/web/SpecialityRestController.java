package com.api.allomed.web;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.allomed.entities.Speciality;
import com.api.allomed.services.interfaces.SpecialityService;

import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/speciality")
@CrossOrigin
public class SpecialityRestController {

    private final SpecialityService specialityService;

    public SpecialityRestController(SpecialityService specialityService) {
        this.specialityService = specialityService;
    }

    @GetMapping("/all")
    public List<Speciality> getAllspecialitys() {
        return specialityService.findAllSpeciality();
    }

}
