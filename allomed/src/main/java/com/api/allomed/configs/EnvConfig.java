package com.api.allomed.configs;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EnvConfig {

    @Bean
    Dotenv dotenv() {
        return Dotenv.configure()
                .directory("./") // Look in project root
                .ignoreIfMissing()
                .load();
    }
}
