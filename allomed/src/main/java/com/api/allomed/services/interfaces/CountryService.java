package com.api.allomed.services.interfaces;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.api.allomed.entities.Country;
import com.api.allomed.enums.CountryEnum;
import com.api.allomed.repository.CountryRepository;

@Service
public class CountryService {
    
    @Autowired
    private CountryRepository countryRepository;

    public List<Country> findAll() {
        return countryRepository.findAll();
    }

    public void init_countries() {
        // Loop through the CountryEnum values to seed the database
        for (CountryEnum countryEnum : CountryEnum.values()) {
            // Check if the country already exists using the String code
            if (!countryRepository.existsById(countryEnum.getCode())) {
                // Persist the new country into the database
                Country country = new Country(countryEnum);
                country.setCreatedAt(new Date());
                country.setUpdatedAt(new Date());
                countryRepository.save(country);
            }
        }
    }
}
