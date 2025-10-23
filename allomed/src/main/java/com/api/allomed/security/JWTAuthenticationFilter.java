package com.api.allomed.security;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import com.api.allomed.helpers.Showlog;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.api.allomed.entities.User;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JWTAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    private final AuthenticationManager authenticationManager;

    public JWTAuthenticationFilter(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @SuppressWarnings("null")
    @Override
    public Authentication attemptAuthentication(HttpServletRequest request,
                                                HttpServletResponse response)
            throws AuthenticationException {
        User user = null;
        try {
            user = new ObjectMapper().readValue(request.getInputStream(), User.class);
        } catch (IOException e) {
            Showlog.show(JWTAuthenticationFilter.class, "Failed to parse user from request: {}", e.getMessage(), e);
        }

        if (user == null) {
            throw new AssertionError("User should not be null");
        }
        return authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword()));
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest request,
                                            HttpServletResponse response, FilterChain chain,
                                            Authentication authResult) {

        org.springframework.security.core.userdetails.User springUser = (org.springframework.security.core.userdetails.User) authResult
                .getPrincipal();

        // Get the single role instead of a list
        String role = springUser.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("USER"); // Default role if not found

        // Generate JWT with a single role
        String jwt = JWT.create()
                .withIssuer("allomed")
                .withClaim("Email", SecParams.SECRET)
                .withSubject(springUser.getUsername())
                .withClaim("role", role) // Store role as a single claim
                .withExpiresAt(new Date(System.currentTimeMillis() + SecParams.EXP_TIME))
                .sign(Algorithm.HMAC512(SecParams.SECRET));

        response.addHeader("Authorization", jwt);
    }

    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request,
                                              HttpServletResponse response, AuthenticationException failed)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        Map<String, Object> data = new HashMap<>();

        if (failed instanceof InternalAuthenticationServiceException) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            data.put("error", "NOT_FOUND");
            data.put("message", "User not found. Please check your credentials.");
        } else if (failed instanceof BadCredentialsException) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            data.put("error", "WRONG_PASSWORD");
            data.put("message", "Incorrect password. Please try again.");
        } else if (failed instanceof DisabledException) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            data.put("error", "DISABLED");
            data.put("message", "This account has been disabled. Please contact support.");
        } else {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            data.put("error", "UNAUTHORIZED");
            data.put("message", "Authentication failed. Please check your credentials.");
        }

        ObjectMapper objectMapper = new ObjectMapper();
        String json = objectMapper.writeValueAsString(data);
        PrintWriter writer = response.getWriter();
        writer.println(json);
        writer.flush();
    }

}
