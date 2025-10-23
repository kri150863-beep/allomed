package com.api.allomed.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/test")
@Tag(name = "Test Controller", description = "Test endpoints for Swagger configuration")
public class TestRestController {

    @GetMapping("/hello")
    @Operation(summary = "Test endpoint", description = "Simple test endpoint to verify Swagger is working")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<String> hello() {
        return ResponseEntity.ok("Hello from allomed API! Swagger is working correctly.");
    }

    @GetMapping("/swagger-test")
    @Operation(summary = "Swagger configuration test", description = "Endpoint to test Swagger configuration and JWT authentication setup")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Swagger configuration is working"),
            @ApiResponse(responseCode = "500", description = "Configuration error")
    })
    @SuppressWarnings("unused")
    public ResponseEntity<Object> swaggerTest() {
        return ResponseEntity.ok(new Object() {
            public final String message = "Swagger configuration is working correctly!";
            public final String timestamp = java.time.LocalDateTime.now().toString();
            public final String version = "1.0.0";
            public final String[] availableEndpoints = {
                    "/api/swagger-ui.html",
                    "/api/v3/api-docs",
                    "/api/test/hello",
                    "/api/test/swagger-test"
            };
        });
    }

    @Value("${MAIL_USERNAME:default Nazir}")
    private String mailUsername;

    @GetMapping("/check-env")
    public String checkEnv() {
        return "Mail username from env: " + mailUsername;
    }
}
