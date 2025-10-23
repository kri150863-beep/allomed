package com.api.allomed.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class AvailabilitySlotAlreadyExists extends Exception {
    
    public AvailabilitySlotAlreadyExists(String message) {
        super(message);
    }
}
