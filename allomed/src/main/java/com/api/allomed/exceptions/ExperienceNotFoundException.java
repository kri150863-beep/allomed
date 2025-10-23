package com.api.allomed.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class ExperienceNotFoundException extends RuntimeException {
    
    public ExperienceNotFoundException(String message) {
        super(message);
    }
}
