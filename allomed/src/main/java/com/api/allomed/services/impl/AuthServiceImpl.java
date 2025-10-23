package com.api.allomed.services.impl;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Calendar;
import java.util.Optional;
import java.util.Date;

import com.api.allomed.helpers.Showlog;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import com.api.allomed.configs.AppConfig;
import com.api.allomed.configs.TokenConfig;
import com.api.allomed.dtos.ChangePasswordRequest;
import com.api.allomed.dtos.RegistrationRequest;
import com.api.allomed.dtos.ResetPasswordRequest;
import com.api.allomed.entities.ResetUserToken;
import com.api.allomed.entities.Role;
import com.api.allomed.entities.Speciality;
import com.api.allomed.entities.User;
import com.api.allomed.entities.VerificationToken;
import com.api.allomed.enums.GenderEnum;
import com.api.allomed.enums.RoleEnum;
import com.api.allomed.exceptions.ExpiredTokenException;
import com.api.allomed.exceptions.InvalidPasswordException;
import com.api.allomed.exceptions.InvalidTokenException;
import com.api.allomed.exceptions.roles.RoleNotFoundException;
import com.api.allomed.exceptions.roles.SpecialityNotFoundException;
import com.api.allomed.exceptions.users.EmailAlreadyExistsException;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.exceptions.users.UsernameAlreadyExistsException;
import com.api.allomed.externals.email.EmailSender;
import com.api.allomed.externals.email.EmailTemplateUtil;
import com.api.allomed.repository.ResetUserTokenRepository;
import com.api.allomed.repository.RoleRepository;
import com.api.allomed.repository.SpecialityRepository;
import com.api.allomed.repository.UserRepository;
import com.api.allomed.repository.VerificationTokenRepository;
import com.api.allomed.services.elasticsearch.UserDocumentService;
import com.api.allomed.services.interfaces.AuthService;
import com.api.allomed.utils.MyRandom;
import com.api.allomed.utils.TokenUtil;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;

    private final ResetUserTokenRepository resetUserTokenRepository;

    private final RoleRepository roleRepository;

    private final SpecialityRepository specialityRepository;

    private final VerificationTokenRepository verificationTokenRepository;

    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    private final EmailSender emailSender;

    private final EmailTemplateUtil emailTemplateUtil;

    private final AppConfig appConfig;

    private final UserDocumentService userDocumentService;

    public AuthServiceImpl(
            UserRepository userRepository, ResetUserTokenRepository resetUserTokenRepository,
            RoleRepository roleRepository, SpecialityRepository specialityRepository,
            VerificationTokenRepository verificationTokenRepository, BCryptPasswordEncoder bCryptPasswordEncoder,
            EmailSender emailSender, EmailTemplateUtil emailTemplateUtil, AppConfig appConfig,
            UserDocumentService userDocumentService
    ) {
        this.userRepository = userRepository;
        this.resetUserTokenRepository = resetUserTokenRepository;
        this.roleRepository = roleRepository;
        this.specialityRepository = specialityRepository;
        this.verificationTokenRepository = verificationTokenRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.emailSender = emailSender;
        this.emailTemplateUtil = emailTemplateUtil;
        this.appConfig = appConfig;
        this.userDocumentService = userDocumentService;
    }

    @Override
    public User registUser(RegistrationRequest request)
            throws UsernameAlreadyExistsException, EmailAlreadyExistsException, RoleNotFoundException {

        Optional<User> username = userRepository.findByUsername(request.getUsername());
        if (username.isPresent()) {
            throw new UsernameAlreadyExistsException("Username already exist");
        }

        Optional<User> _user = userRepository.findByEmail(request.getEmail());
        if (_user.isPresent()) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(bCryptPasswordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setGender(GenderEnum.valueOf(request.getGender()));
        user.setBirthdate(request.getBirthdate());
        user.setEnabled(request.getEnabled() != null ? request.getEnabled() : false);
        user.setCreatedAt(Timestamp.from(Instant.now()));
        user.setUpdatedAt(Timestamp.from(Instant.now()));

        if (request.getRole() == RoleEnum.PATIENT) {
            user.setCodeUHID(MyRandom.codeUHID());
        }

        Role role = roleRepository.findByName(request.getRole())
                .orElseThrow(() -> new RoleNotFoundException("Role not found"));
        user.setRole(role);

        if (request.getSpeciality() != null) {
            Speciality speciality = specialityRepository.findByName(request.getSpeciality())
                    .orElseThrow(() -> new SpecialityNotFoundException("Speciality not found"));
            user.setSpeciality(speciality);
        }
        // save user
        User saveUser = userRepository.save(user);
        if (saveUser != null) {
            // Index user to Elasticsearch
            userDocumentService.saveUserDocument(saveUser);
            showlog("Successfully saved user with ID '{}'.", saveUser.getId());
        }

        if (user.getRole().getName() == RoleEnum.ADMIN) {
            return user;
        }

        // generate code
        String code = MyRandom.randomCode();
        // save token
        VerificationToken token = new VerificationToken(code, user);
        verificationTokenRepository.save(token);

        // envoyer par email pour valider email de utilisation
        String emailBody = emailTemplateUtil.sendEmailConfirmPassword(user.getUsername(), code);
        emailSender.sendEmail(user.getEmail(), emailBody);

        showlog("Sending password confirmation email to '{}'.", user.getEmail());
        return user;
    }

    @Override
    public String resendCode(String email) throws UserNotFoundException {

        Optional<User> user = userRepository.findByEmail(email);
        if (user.isEmpty()) {
            throw new UserNotFoundException("User not found. Please check your credentials.");
        }
        // generate code
        String code = MyRandom.randomCode();

        Optional<VerificationToken> verifToken = verificationTokenRepository.findByUser(user.get());
        verifToken.ifPresent(verificationTokenRepository::delete);

        // save token
        VerificationToken token = new VerificationToken(code, user.get());
        verificationTokenRepository.save(token);

        // envoyer par email pour valider email de utilisation
        String emailBody = emailTemplateUtil.sendEmailConfirmPassword(user.get().getUsername(), code);
        emailSender.sendEmail(email, emailBody);
        showlog("Sending password confirmation email to '{}'.", email);
        return "code send";
    }

    @Override
    public User validateToken(String code) throws InvalidTokenException, ExpiredTokenException {

        VerificationToken token = verificationTokenRepository.findByToken(code);
        if (token == null) {
            throw new InvalidTokenException("Invalid verification code. Please try again.");
        }

        User user = token.getUser();
        Calendar calendar = Calendar.getInstance();
        if ((token.getExpirationTime().getTime() - calendar.getTime().getTime()) <= 0) {
            verificationTokenRepository.delete(token);
            throw new ExpiredTokenException("This code is no longer valid. It may have expired.");
        }
        user.setEnabled(true);
        user.setUpdatedAt(Timestamp.from(Instant.now()));
        userRepository.save(user);
        showlog("User '{}' has been enabled and updated at {}.", user.getEmail(), user.getUpdatedAt());

        return user;
    }

    @Override
    public String sendResetPasswordEmail(String email) throws UserNotFoundException {

        Optional<User> userOptional = userRepository.findByEmail(email);
        if (userOptional.isEmpty()) {
            throw new UserNotFoundException("No account found with this email address.");
        }

        User user = userOptional.get();
        if (user.getEnabled() == false) {
            throw new UserNotFoundException("Account not enabled. Activate it via the email we sent you.");
        }
        String token = TokenUtil.generateResetToken(email);

        // Check if the user already has a reset token
        Optional<ResetUserToken> existingToken = resetUserTokenRepository.findByUser(user);
        // If a token already exists, delete the old token or update it (depending on
        // your use case)
        existingToken.ifPresent(resetUserTokenRepository::delete);

        // Save the token in the database
        ResetUserToken resetUserToken = new ResetUserToken();
        resetUserToken.setToken(token);
        resetUserToken.setUser(user);
        resetUserToken.setExpirationTime(new Date(System.currentTimeMillis() + TokenConfig.EXPIRATION_TIME));
        resetUserToken.setCreatedAt(new Date());
        resetUserToken.setUpdatedAt(new Date());
        resetUserTokenRepository.save(resetUserToken);

        // envoyer par email pour valider email de utilisation le resetLink vient du
        // frontend
        String resetLink = UriComponentsBuilder.fromUriString(appConfig.getBaseUrl())
                .path("/auth/create-password")
                .queryParam("token", token)
                .build()
                .toUriString(); // à modifier après integration de Angular.
        showlog("Generated reset password link for user '{}': {}", user.getEmail(), resetLink);

        String emailBody = emailTemplateUtil.sendEmailResetPassword(resetLink);
        emailSender.sendEmail(user.getEmail(), emailBody);

        showlog("Password reset email sent to '{}'.", user.getEmail());
        return "Email sent successfully";
    }

    @Override
    public String resetPassword(ResetPasswordRequest request) throws InvalidTokenException {
        String email = TokenUtil.extractEmail(request.getToken());
        Optional<User> userOptional = userRepository.findByEmail(email);
        if (userOptional.isEmpty()) {
            throw new InvalidTokenException("Unable to verify token. User data is incomplete or missing.");
        }

        User user = userOptional.get();
        // Delete the token from the database
        ResetUserToken resetUserToken = resetUserTokenRepository
                .findByTokenAndUser(request.getToken(), user)
                .orElseThrow(() -> new InvalidTokenException("Invalid or expired verification token. Please try again."));

        showlog("Deleting reset token for user '{}'.", user.getEmail());
        resetUserTokenRepository.delete(resetUserToken);

        showlog("Updating password for user '{}'.", user.getEmail());
        user.setPassword(bCryptPasswordEncoder.encode(request.getPassword()));
        user.setUpdatedAt(new Date());
        userRepository.save(user);

        showlog("Password successfully updated for user '{}'.", user.getEmail());
        return "Password reset successfully";
    }

    @Override
    public String changePassword(ChangePasswordRequest request) throws InvalidTokenException, InvalidPasswordException {

        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());
        if (userOptional.isEmpty()) {
            throw new InvalidTokenException("No user found with the provided information.");
        }

        User user = userOptional.get();

        // Check if the old password provided matches the user's current password
        if (!bCryptPasswordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new InvalidPasswordException("The current password you entered is incorrect.");
        }

        showlog("Changing password for user '{}'.", user.getEmail());
        user.setPassword(bCryptPasswordEncoder.encode(request.getNewPassword()));
        user.setUpdatedAt(new Date());

        userRepository.save(user);
        showlog("Password changed successfully", user.getEmail());

        return "Password changed successfully";
    }

    private void showlog(String message, Object... args) {
        Showlog.show(AppointmentServiceImpl.class, message, args);
    }

}
