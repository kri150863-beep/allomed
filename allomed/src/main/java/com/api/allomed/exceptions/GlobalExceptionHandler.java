package com.api.allomed.exceptions;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import com.api.allomed.exceptions.roles.RoleNotFoundException;
import com.api.allomed.exceptions.users.EmailAlreadyExistsException;
import com.api.allomed.exceptions.users.UsernameAlreadyExistsException;

@ControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(Exception.class) // Catch all other exceptions
        public ResponseEntity<Map<String, Object>> handleGlobalException(Exception ex, WebRequest request) {
                return buildErrorResponse(ex, HttpStatus.INTERNAL_SERVER_ERROR, request);
        }

        private ResponseEntity<Map<String, Object>> buildErrorResponse(Exception ex, HttpStatus status,
                        WebRequest request) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("timestamp", LocalDateTime.now());
                errorResponse.put("status", status.value());
                errorResponse.put("error", status.getReasonPhrase());
                errorResponse.put("message", ex.getMessage());
                errorResponse.put("path", ((ServletWebRequest) request).getRequest().getRequestURI()); // Get dynamic
                                                                                                       // request path
                return new ResponseEntity<>(errorResponse, status);
        }

        @ExceptionHandler(RoleNotFoundException.class)
        public ResponseEntity<Map<String, Object>> handleRoleNotFoundException(RoleNotFoundException ex,
                        WebRequest request) {
                return buildErrorResponse(ex, HttpStatus.NOT_FOUND, request);
        }

        @ExceptionHandler(EmailAlreadyExistsException.class)
        public ResponseEntity<Map<String, Object>> handleEmailAlreadyExistsException(EmailAlreadyExistsException ex,
                        WebRequest request) {
                return buildErrorResponse(ex, HttpStatus.NOT_FOUND, request);
        }

        @ExceptionHandler(UsernameAlreadyExistsException.class)
        public ResponseEntity<Map<String, Object>> handleUsernameAlreadyExistsException(UsernameAlreadyExistsException ex,
                        WebRequest request) {
                return buildErrorResponse(ex, HttpStatus.NOT_FOUND, request);
        }

        @ExceptionHandler(EducationNotFoundException.class)
        public ResponseEntity<Map<String, Object>> handleEducationNotFound(EducationNotFoundException ex,
                        WebRequest request) {
                return buildErrorResponse(ex, HttpStatus.NOT_FOUND, request);
        }

        @ExceptionHandler(InvalidTokenException.class)
        public ResponseEntity<Map<String, Object>> handleInvalidTokenException(InvalidTokenException ex,
                        WebRequest request) {
                return buildErrorResponse(ex, HttpStatus.NOT_FOUND, request);
        }

        @ExceptionHandler(ExpiredTokenException.class)
        public ResponseEntity<Map<String, Object>> handleExpiredTokenException(ExpiredTokenException ex,
                        WebRequest request) {
                return buildErrorResponse(ex, HttpStatus.BAD_REQUEST, request);
        }

        @ExceptionHandler(LocationNotFoundException.class)
        public ResponseEntity<Map<String, Object>> handleLocationNotFoundException(LocationNotFoundException ex,
                        WebRequest request) {
                return buildErrorResponse(ex, HttpStatus.NOT_FOUND, request);
        }

        @ExceptionHandler(DayNotFoundException.class)
        public ResponseEntity<Map<String, Object>> handleDayNotFoundException(DayNotFoundException ex,
                        WebRequest request) {
                return buildErrorResponse(ex, HttpStatus.NOT_FOUND, request);
        }
}
