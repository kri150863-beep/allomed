package com.api.allomed.services.interfaces;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.api.allomed.entities.Currency;
import com.api.allomed.enums.CurrencyEnum;
import com.api.allomed.repository.CurrencyRepository;

@Service
public class CurrencyService {
    
    @Autowired
    private CurrencyRepository currencyRepository;

    public List<Currency> findAll() {
        return currencyRepository.findAll();
    }

    public void init_currencies() {
        // Loop through the CurrencyEnum values to seed the database
        for (CurrencyEnum currencyEnum : CurrencyEnum.values()) {
            // Check if the Currency already exists using the String code
            if (!currencyRepository.existsById(currencyEnum.getCode())) {
                // Persist the new Currency into the database
                Currency currency = new Currency(currencyEnum);
                currency.setCreatedAt(new Date());
                currency.setUpdatedAt(new Date());
                currencyRepository.save(currency);
            }
        }
    }

}
