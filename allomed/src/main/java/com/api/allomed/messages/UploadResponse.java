package com.api.allomed.messages;

import lombok.Data;

@Data
public class UploadResponse {

    // Getters and Setters
    private int status;
    private String message;

    public UploadResponse(int status, String message) {
        this.status = status;
        this.message = message;
    }

}
