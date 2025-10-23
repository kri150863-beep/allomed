package com.api.allomed.web;

import java.util.List;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.allomed.entities.Country;
import com.api.allomed.services.interfaces.CountryService;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/country")
public class CountryRestController {
    
    private final CountryService countryService;

    public CountryRestController(CountryService countryService) {
        this.countryService = countryService;
    }

    @GetMapping("/all")
    public List<Country> all() {
        return countryService.findAll();
    }
    
}
