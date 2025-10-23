package com.api.allomed.services.interfaces;

import com.api.allomed.dtos.ChangePasswordRequest;
import com.api.allomed.dtos.RegistrationRequest;
import com.api.allomed.dtos.ResetPasswordRequest;
import com.api.allomed.entities.User;
import com.api.allomed.exceptions.ExpiredTokenException;
import com.api.allomed.exceptions.InvalidPasswordException;
import com.api.allomed.exceptions.InvalidTokenException;
import com.api.allomed.exceptions.roles.RoleNotFoundException;
import com.api.allomed.exceptions.users.EmailAlreadyExistsException;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.exceptions.users.UsernameAlreadyExistsException;

public interface AuthService {

    User registUser(RegistrationRequest request)
            throws UsernameAlreadyExistsException, EmailAlreadyExistsException, RoleNotFoundException;

    String resendCode(String email) throws UserNotFoundException;

    User validateToken(String code) throws InvalidTokenException, ExpiredTokenException;

    String sendResetPasswordEmail(String email) throws UserNotFoundException;

    String resetPassword(ResetPasswordRequest request) throws InvalidTokenException;

    String changePassword(ChangePasswordRequest request) throws InvalidTokenException, InvalidPasswordException;
}
