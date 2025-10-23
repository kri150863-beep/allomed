package com.api.allomed.services.impl;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import com.api.allomed.helpers.Showlog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.api.allomed.dtos.users.UserRequestDTO;
import com.api.allomed.entities.FileProfile;
import com.api.allomed.entities.Role;
import com.api.allomed.entities.User;
import com.api.allomed.enums.RoleEnum;
import com.api.allomed.enums.SpecialityEnum;
import com.api.allomed.exceptions.roles.RoleNotFoundException;
import com.api.allomed.exceptions.users.EmailAlreadyExistsException;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.exceptions.users.UsernameAlreadyExistsException;
import com.api.allomed.mappers.UserRequestMapper;
import com.api.allomed.repository.FileProfileRepository;
import com.api.allomed.repository.RoleRepository;
import com.api.allomed.repository.UserRepository;
import com.api.allomed.repository.VerificationTokenRepository;
import com.api.allomed.services.elasticsearch.UserDocumentService;
import com.api.allomed.services.interfaces.UserService;

import jakarta.transaction.Transactional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    private final FileProfileRepository fileProfileRepository;

    private final UserRequestMapper userRequestMapper;

    private final VerificationTokenRepository verificationTokenRepository;

    private final UserDocumentService userDocumentService;

    public UserServiceImpl(
            UserRepository userRepository, RoleRepository roleRepository, FileProfileRepository fileProfileRepository,
            UserRequestMapper userRequestMapper, VerificationTokenRepository verificationTokenRepository,
            UserDocumentService userDocumentService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.fileProfileRepository = fileProfileRepository;
        this.userRequestMapper = userRequestMapper;
        this.verificationTokenRepository = verificationTokenRepository;
        this.userDocumentService = userDocumentService;
    }

    @Override
    public Page<User> findAllUsers(int page, int size) {

        showlog("Fetching users page {} with size {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<User> userPage = userRepository.findByRole_NameNot(RoleEnum.ADMIN, pageable);

        if (userPage.isEmpty()) {
            showWarn("No users found in the repository.");
        } else {
            showlog("Successfully fetched {} users from the repository.", userPage.getTotalElements());
        }
        return userPage;
    }

    @Override
    public User createUser(User user)
            throws RoleNotFoundException, UsernameAlreadyExistsException, EmailAlreadyExistsException {

        showlog("Attempting to fetch role '{}' for the user.", user.getRole().getName());
        Role role = roleRepository.findByName(user.getRole().getName())
                .orElseThrow(() -> {
                    showError("Role '{}' not found.", user.getRole().getName());
                    return new RoleNotFoundException("Role not found");
                });

        Optional<User> _user = userRepository.findByEmail(user.getEmail());
        if (_user.isPresent()) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        Optional<User> username = userRepository.findByUsername(user.getUsername());
        if (username.isPresent()) {
            throw new UsernameAlreadyExistsException("Username already exist");
        }

        user.setRole(role);
        user.setCreatedAt(Timestamp.from(Instant.now()));
        user.setUpdatedAt(Timestamp.from(Instant.now()));

        showlog("Successfully assigned role '{}' to the user.", user.getRole().getName());
        showlog("Saving user with updated role.");

        User saveUser = userRepository.save(user);
        if (saveUser != null) {
            // Index user to Elasticsearch
            userDocumentService.saveUserDocument(saveUser);
            showlog("Successfully saved user with ID '{}'.", saveUser.getId());
        }
        return saveUser;
    }

    @Override
    public UserRequestDTO editUser(User user) throws UserNotFoundException {

        User u = userRequestMapper.fromUserRequestDTOToUser(findUserById(user.getId()));
        u.setFirstName(user.getFirstName() != null ? user.getFirstName() : u.getFirstName());
        u.setLastName(user.getLastName() != null ? user.getLastName() : u.getLastName());
        u.setGender(user.getGender() != null ? user.getGender() : u.getGender());
        u.setBirthdate(user.getBirthdate() != null ? user.getBirthdate() : u.getBirthdate());
        u.setPhone(user.getPhone() != null ? user.getPhone() : u.getPhone());
        u.setBio(user.getBio() != null ? user.getBio() : u.getBio());
        u.setAddress(user.getAddress() != null ? user.getAddress() : u.getAddress());
        u.setArea(user.getArea() != null ? user.getArea() : u.getArea());
        u.setCity(user.getCity() != null ? user.getCity() : u.getCity());
        u.setCountry(user.getCountry() != null ? user.getCountry() : u.getCountry());
        u.setPostcode(user.getPostcode() != null ? user.getPostcode() : u.getPostcode());
        u.setUpdatedAt(new Date());

        showlog("Saving user with updated role.");
        userRepository.save(u);
        return userRequestMapper.fromUserRequestToUserRequestDTO(u);
    }

    @Override
    public UserRequestDTO findUserById(Long id) throws UserNotFoundException {

        showlog("Attempting to fetch user with ID '{}'.", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    showError("User with ID '{}' not found.", id);
                    return new UserNotFoundException("User not found");
                });

        System.out.println("User found: " + user.getId());
        List<FileProfile> files = fileProfileRepository.findByUser(user.getId());
        user.setFileProfile(files);

        showlog("Successfully fetched user with ID '{}'.", id);
        return userRequestMapper.fromUserRequestToUserRequestDTO(user);
    }

    @Override
    @Transactional
    public UserRequestDTO findUserByUsername(String username) throws UserNotFoundException {

        showlog("Attempting to fetch user with username '{}'.", username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    showError("User with username '{}' not found.", username);
                    return new UserNotFoundException("User not found");
                });

        List<FileProfile> files = fileProfileRepository.findByUser(user.getId());
        user.setFileProfile(files);

        showlog("Successfully fetched user with username '{}'.", username);
        return userRequestMapper.fromUserRequestToUserRequestDTO(user);
    }

    @Override
    public String deleteUser(Long id) throws UserNotFoundException {

        showlog("Attempting to delete user with ID '{}'.", id);
        Optional<User> user = userRepository.findById(id);

        if (user.isPresent()) {
            showlog("User with ID '{}' found.", id);
            verificationTokenRepository.deleteById(id); // Delete related tokens
            userRepository.delete(user.get()); // Delete user after tokens are removed
            userDocumentService.deleteUserDocument(id.toString()); // Delete user document from Elasticsearch

            showlog("User with ID '{}' and related tokens deleted successfully.", id);
            return "User deleted successfully";
        } else {
            showError("User with ID '{}' not found.", id);
            throw new UserNotFoundException("User not found");
        }
    }

    @Override
    public Page<UserRequestDTO> findAllDoctors(int page, int size) {

        showlog("Fetching users page {} with size {}", page, size);
        Pageable pageable = PageRequest.of(page, size);

        Page<User> users = userRepository.findByRoleName(RoleEnum.DOCTOR, pageable);

        if (users.isEmpty()) {
            showWarn("No users found in the repository.");
        } else {
            showlog("Successfully fetched {} users from the repository.", users.getTotalElements());
        }

        return users.map(userRequestMapper::fromUserRequestToUserRequestDTO);
    }

    @Override
    public Page<UserRequestDTO> findLandingDoctors(int page, int size) {

        showlog("Fetching Doctors page {} with size {}", page, size);
        Pageable pageable = PageRequest.of(page, size);

        Page<User> users = userRepository.findByRoleNameAndEnabledTrue(RoleEnum.DOCTOR, pageable);

        if (users.isEmpty()) {
            showWarn("No users found in the repository.");
        } else {
            showlog("Successfully fetched {} users from the repository.", users.getTotalElements());
        }

        return users.map(userRequestMapper::fromUserRequestToUserRequestDTO);
    }

    @Override
    public Page<UserRequestDTO> findLandingDoctorBySpeciality(SpecialityEnum specialityName, int page, int size) {

        showlog("Fetching Doctors page {} with size {}", page, size);
        Pageable pageable = PageRequest.of(page, size);

        Page<User> users = userRepository.findBySpecialityNameAndEnabledTrue(specialityName, pageable);

        if (users.isEmpty()) {
            showWarn("No users found in the repository.");
        } else {
            showlog("Successfully fetched {} users from the repository.", users.getTotalElements());
        }

        return users.map(userRequestMapper::fromUserRequestToUserRequestDTO);
    }

    public Page<UserRequestDTO> searchDoctors(String keyword, int page, int size) {
        showlog("Fetching Doctors page {} with size {}", page, size);
        Pageable pageable = PageRequest.of(page, size);

        Page<User> users = userRepository.searchDoctors(keyword, pageable);

        if (users.isEmpty()) {
            showWarn("No users found in the repository.");
        } else {
            showlog("Successfully fetched {} users from the repository.", users.getTotalElements());
        }

        return users.map(userRequestMapper::fromUserRequestToUserRequestDTO);
    }

    @Override
    public Page<UserRequestDTO> findAllPatients(int page, int size) {

        showlog("Fetching users page {} with size {}", page, size);
        Pageable pageable = PageRequest.of(page, size);

        Page<User> users = userRepository.findByRoleName(RoleEnum.PATIENT, pageable);

        if (users.isEmpty()) {
            showWarn("No users found in the repository.");
        } else {
            showlog("Successfully fetched {} users from the repository.", users.getTotalElements());
        }

        return users.map(userRequestMapper::fromUserRequestToUserRequestDTO);
    }

    @Override
    public String toggleUserEnabled(Long id) throws UserNotFoundException {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        user.setEnabled(user.getEnabled() == null || !user.getEnabled());
        userRepository.save(user);

        if (user.getEnabled()) {
            showlog("User with ID '{}' has been enabled.", id);
            return "User has been enabled";
        } else {
            showlog("User with ID '{}' has been disabled.", id);
            return "User has been disabled";
        }
    }

    @Override
    public Page<UserRequestDTO> findAllSecretaries(int page, int size) {

        showlog("Fetching users page {} with size {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<User> users = userRepository.findByRoleNameAndEnabledTrue(RoleEnum.SECRETARY, pageable);

        if (users.isEmpty()) {
            showWarn("No users found in the repository.");
        } else {
            showlog("Successfully fetched {} users from the repository.", users.getTotalElements());
        }

        return users.map(userRequestMapper::fromUserRequestToUserRequestDTO);
    }

    @Override
    public Page<UserRequestDTO> findAllAgents(int page, int size) {

        showlog("Fetching users page {} with size {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<User> users = userRepository.findByRoleName(RoleEnum.AGENT, pageable);

        if (users.isEmpty()) {
            showWarn("No users found in the repository.");
        } else {
            showlog("Successfully fetched {} users from the repository.", users.getTotalElements());
        }

        return users.map(userRequestMapper::fromUserRequestToUserRequestDTO);
    }

    private void showlog(String message, Object... args) {
        Showlog.show(AppointmentServiceImpl.class, message, args);
    }

    private void showError(String message, Object... args) {
        Showlog.error(AppointmentServiceImpl.class, message, args);
    }

    private void showWarn(String message, Object... args) {
        Showlog.warning(AppointmentServiceImpl.class, message, args);
    }
}
