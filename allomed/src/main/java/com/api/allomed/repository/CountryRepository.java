package com.api.allomed.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.api.allomed.entities.Country;

public interface CountryRepository extends JpaRepository<Country, String> {
    
}
