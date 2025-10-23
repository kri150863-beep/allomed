package com.api.allomed.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.api.allomed.services.interfaces.AuthService;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JWTAuthorizationFilter extends OncePerRequestFilter {

    @SuppressWarnings("unused")
    private final AuthService authService;

    // ✅ Inject AuthService via constructor
    public JWTAuthorizationFilter(AuthService authService) {
        this.authService = authService;
    }

    private static final List<String> SWAGGER_WHITELIST = List.of(
            "/v3/api-docs",
            "/swagger-ui",
            "/swagger-resources",
            "/webjars",
            "/api-docs",
            "/swagger-ui.html",
            "/swagger-config",
            "/api/v3/api-docs",
            "/api/swagger-ui",
            "/api/swagger-ui.html");

    @SuppressWarnings({"null", "NullableProblems"})
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain
    ) throws ServletException, IOException {

        String path = request.getRequestURI();

        // Skip filter for Swagger endpoints
        if (SWAGGER_WHITELIST.stream().anyMatch(path::startsWith)) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith(SecParams.PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = authHeader.substring(SecParams.PREFIX.length());
            DecodedJWT decodedJWT = JWT.require(Algorithm.HMAC512(SecParams.SECRET))
                    .build()
                    .verify(token);

            String username = decodedJWT.getSubject();
            String role = decodedJWT.getClaim("role").asString();

            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    username,
                    null,
                    List.of(new SimpleGrantedAuthority(role)));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);

        } catch (TokenExpiredException e) {
            sendErrorResponse(response,
                    "Token Expired", e.getMessage());
        } catch (JWTVerificationException e) {
            sendErrorResponse(response,
                    "Invalid Token", e.getMessage());
        }
    }

    private void sendErrorResponse(HttpServletResponse response,
                                   String error,
                                   String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write(
                "{\"error\":\"%s\",\"message\":\"%s\"}".formatted(error, message));
    }


}
