package com.api.allomed.security;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.api.allomed.services.interfaces.AuthService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

        @Autowired
        AuthenticationManager authMgr;

        @Autowired
        private AuthService authService;

        @Bean
        CorsConfigurationSource corsConfigurationSource() {
                CorsConfiguration configuration = new CorsConfiguration();
                configuration.setAllowedOrigins(
                                List.of("http://localhost:4100", "http://localhost:4200", "http://localhost"));
                configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
                configuration.setAllowedHeaders(List.of("Authorization", "Cache-Control", "Content-Type"));
                configuration.setExposedHeaders(List.of("Authorization"));
                configuration.setAllowCredentials(true);
                configuration.setMaxAge(3600L);

                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", configuration);
                return source;
        }

        @Bean
        SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
                http
                                // Disable CSRF and enable CORS
                                .csrf(AbstractHttpConfigurer::disable)
                                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                                // Set session management to stateless
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                // Configure authorization rules
                                .authorizeHttpRequests(requests -> requests
                                                .requestMatchers("/ws/**").permitAll()
                                                // Swagger and API docs - Allow all Swagger related endpoints
                                                .requestMatchers(SecurityConfigConstants.SWAGGER_TEST_ENDPOINTS)
                                                .permitAll()
                                                // Public endpoints
                                                .requestMatchers(SecurityConfigConstants.PUBLIC_ENDPOINTS).permitAll()
                                                // Role-based endpoints
                                                .requestMatchers(SecurityConfigConstants.ADMIN_ENDPOINTS)
                                                .hasAuthority("ADMIN")
                                                .requestMatchers(SecurityConfigConstants.ALL_ROLES_ENDPOINTS)
                                                .hasAnyAuthority(SecurityConfigConstants.ALL_ROLES)
                                                .requestMatchers(
                                                                SecurityConfigConstants.ALL_ROLES_EXCEPT_PATIENT_ENDPOINTS)
                                                .hasAnyAuthority(SecurityConfigConstants.ALL_ROLES_EXCEPT_PATIENT)
                                                // All other requests require authentication
                                                .anyRequest().authenticated())

                                // Add JWT filters
                                .addFilterBefore(new JWTAuthenticationFilter(authMgr),
                                                UsernamePasswordAuthenticationFilter.class)
                                .addFilterBefore(new JWTAuthorizationFilter(authService),
                                                UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }

}
