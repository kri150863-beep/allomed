package com.api.allomed.utils;

import java.util.Date;

import com.api.allomed.configs.TokenConfig;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;

public class TokenUtil {

    public static String generateResetToken(String email) {
        return JWT.create()
                .withSubject(email)
                .withExpiresAt(new Date(System.currentTimeMillis() + TokenConfig.EXPIRATION_TIME))
                .sign(Algorithm.HMAC512(TokenConfig.SECRET_KEY));
    }

    public static String extractEmail(String token) {
        return JWT.require(Algorithm.HMAC512(TokenConfig.SECRET_KEY))
                .build()
                .verify(token)
                .getSubject();
    }
}
