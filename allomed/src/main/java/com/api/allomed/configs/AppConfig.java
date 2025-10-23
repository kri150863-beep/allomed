package com.api.allomed.configs;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    public String getBaseUrl() {
        return "http://localhost:4200"; //"http://localhost:4200
    }

    @Value("${upload.base-dir:#{systemProperties['user.home'] + '/Desktop'}}")
    private String BASE_DIR;

    public String getBaseDir() {
        return BASE_DIR;
    }

    private static final String ROOT_PATH = "allomed";
    private static final String PROFILE_IMAGE_PATH = "profileImages/ID";
    private static final String CONSULTATION_PATH = "consultations/ID";

    public Map<String, String> getPaths() {
        return Map.of(
                "ROOT_PATH", ROOT_PATH,
                "PROFILE_IMAGE_PATH", PROFILE_IMAGE_PATH,
                "CONSULTATION_PATH", CONSULTATION_PATH);
    }

}
