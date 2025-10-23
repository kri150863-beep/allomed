package com.api.allomed.services.interfaces;

import org.springframework.data.domain.Page;

import com.api.allomed.dtos.users.UserRequestDTO;
import com.api.allomed.entities.User;
import com.api.allomed.enums.SpecialityEnum;
import com.api.allomed.exceptions.roles.RoleNotFoundException;
import com.api.allomed.exceptions.users.EmailAlreadyExistsException;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.exceptions.users.UsernameAlreadyExistsException;

public interface UserService {

    User createUser(User user)
            throws RoleNotFoundException, UsernameAlreadyExistsException, EmailAlreadyExistsException;

    // List<User> findAllUsers();
    Page<User> findAllUsers(int page, int size);

    UserRequestDTO findUserByUsername(String username) throws UserNotFoundException;

    UserRequestDTO findUserById(Long id) throws UserNotFoundException;

    String deleteUser(Long id) throws UserNotFoundException;

    UserRequestDTO editUser(User user) throws UserNotFoundException;

    Page<UserRequestDTO> findAllDoctors(int page, int size);

    Page<UserRequestDTO> findAllPatients(int page, int size);

    String toggleUserEnabled(Long id) throws UserNotFoundException;

    Page<UserRequestDTO> findAllSecretaries(int page, int size);

    Page<UserRequestDTO> findAllAgents(int page, int size);

    Page<UserRequestDTO> findLandingDoctors(int page, int size);

    Page<UserRequestDTO> searchDoctors(String keyword, int page, int size);

    Page<UserRequestDTO> findLandingDoctorBySpeciality(SpecialityEnum specialityName, int page, int size);
}
