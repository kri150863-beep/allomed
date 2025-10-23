package com.api.allomed.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class AppointmentNotFoundException extends RuntimeException {
    
    public AppointmentNotFoundException(String message) {
        super(message);
    }
    
}
