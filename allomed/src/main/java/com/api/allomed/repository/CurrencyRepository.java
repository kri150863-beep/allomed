package com.api.allomed.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.api.allomed.entities.Currency;

public interface CurrencyRepository extends JpaRepository<Currency, String> {
    
}
