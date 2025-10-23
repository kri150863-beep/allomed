package com.api.allomed.web;

import java.util.Collections;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.api.allomed.dtos.ChangePasswordRequest;
import com.api.allomed.dtos.RegistrationRequest;
import com.api.allomed.dtos.ResetPasswordRequest;
import com.api.allomed.dtos.users.UserRequestDTO;
import com.api.allomed.exceptions.ExpiredTokenException;
import com.api.allomed.exceptions.InvalidPasswordException;
import com.api.allomed.exceptions.InvalidTokenException;
import com.api.allomed.exceptions.roles.RoleNotFoundException;
import com.api.allomed.exceptions.users.EmailAlreadyExistsException;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.exceptions.users.UsernameAlreadyExistsException;
import com.api.allomed.mappers.UserRequestMapper;
import com.api.allomed.services.interfaces.AuthService;

@RestController
public class AuthRestController {

    private final AuthService authService;

    private final UserRequestMapper userRequestMapper;

    public AuthRestController(AuthService authService, UserRequestMapper userRequestMapper) {
        this.authService = authService;
        this.userRequestMapper = userRequestMapper;
    }

    /**
     * Registers a new user with the provided registration request.
     *
     * @param entity the registration request containing the user details
     * @return the registered user entity
     */
    @PostMapping("/register")
    public UserRequestDTO register(@RequestBody RegistrationRequest entity)
            throws UsernameAlreadyExistsException, EmailAlreadyExistsException, RoleNotFoundException {
        return userRequestMapper.fromUserRequestToUserRequestDTO(authService.registUser(entity));
    }

    @GetMapping("/verifyEmail/{code}")
    public UserRequestDTO verifyEmail(@PathVariable String code) throws InvalidTokenException, ExpiredTokenException {
        return userRequestMapper.fromUserRequestToUserRequestDTO(authService.validateToken(code));
    }

    @GetMapping("/resendCode/{email}")
    public ResponseEntity<Map<String, String>> resendCode(@PathVariable String email) {
        String res = authService.resendCode(email);
        return ResponseEntity.ok(Collections.singletonMap("message", res));
    }
    
    @GetMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(@RequestParam String email) throws UserNotFoundException {
        String res = authService.sendResetPasswordEmail(email);
        return ResponseEntity.ok(Collections.singletonMap("message", res));
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestBody ResetPasswordRequest request) throws InvalidTokenException {
        return authService.resetPassword(request);
    }

    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(@RequestBody ChangePasswordRequest request)
            throws InvalidTokenException, InvalidPasswordException {
        String res = authService.changePassword(request);
        return ResponseEntity.ok(Collections.singletonMap("message", res));
    }
}
