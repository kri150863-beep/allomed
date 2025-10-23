package com.api.allomed.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class AppointmentAlreadyCreatedException extends RuntimeException {
    
    public AppointmentAlreadyCreatedException(String message) {
        super(message);
    }
}
