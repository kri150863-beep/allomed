package com.api.allomed.dtos;

import lombok.Data;

@Data
public class ResetPasswordRequest {
    
    private String token;
    private String password;
}
