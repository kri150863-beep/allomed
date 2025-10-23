package com.api.allomed.security;

public class SecurityConfigConstants {

    public static final String[] ALL_ROLES_EXCEPT_PATIENT = {
            "ADMIN", "DOCTOR", "SECRETARY", "BUSINESS"
    };

    public static final String[] ALL_ROLES = {
            "ADMIN", "DOCTOR", "SECRETARY", "AGENT", "PATIENT", "BUSINESS"
    };

    public static final String[] PUBLIC_ENDPOINTS = {
            "/login", "/register", "/verifyEmail/**", "/forgot-password", "/reset-password",
            "/seeders/**", "/role/all", "/resendCode/**", "/hello", "/test/**", "/speciality/all",
            "/landing/**", "/user-document/**"
    };

    public static final String[] ADMIN_ENDPOINTS = {
            "/user/all", "/user/delete/**", "/user/doctors", "/user/patients/**",
            "/user/toggleEnabled/**",
    };

    public static final String[] ALL_ROLES_EXCEPT_PATIENT_ENDPOINTS = {
            "/expertise/**", "/educational/**", "/achievement/**", "/location/**", "/experience/**",
            "/availability/**", "/doctor-secretary/**", "/user/secretaries", "/user/agents",
    };

    public static final String[] ALL_ROLES_ENDPOINTS = {
            "/user/delete/**", "/country/**", "/day/**", "/change-password", "/user/username/**",
            "/expertise/all/**", "/educational/all/**", "/achievement/all/**", "/experience/all/**",
            "/user/username/**", "/user/edit", "/search/**", "/location/all/**", "/availability/all/**",
            "/appointment/**", "/image/**", "/consultation/**", "/file-consultation/**", "/file-user/**",
            "/file-profile/**", "/user/**", "/statistic/**", "/chat/**",
    };

    public static final String[] SWAGGER_TEST_ENDPOINTS = {
            "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/swagger-resources/**",
            "/webjars/**", "/api-docs/**", "/swagger-ui/index.html", "/swagger-config",
            "/api/v3/api-docs/**", "/api/swagger-ui/**", "/api/swagger-ui.html",
    };
}
