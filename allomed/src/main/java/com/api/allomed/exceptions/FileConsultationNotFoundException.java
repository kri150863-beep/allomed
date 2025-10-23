package com.api.allomed.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class FileConsultationNotFoundException extends RuntimeException {
    
    public FileConsultationNotFoundException(String message) {
        super(message);
    }
}
