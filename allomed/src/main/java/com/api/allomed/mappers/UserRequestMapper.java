package com.api.allomed.mappers;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.api.allomed.dtos.SecretaryDTO;
import com.api.allomed.dtos.users.UserRequestDTO;
import com.api.allomed.entities.User;
import com.api.allomed.repository.UserRepository;

@Component
public class UserRequestMapper {

    private final UserRepository userRepository;

    public UserRequestMapper(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // convert Location to LocationDTO
    public UserRequestDTO fromUserRequestToUserRequestDTO(User user) {

        UserRequestDTO userRequestDTO = new UserRequestDTO();
        BeanUtils.copyProperties(user, userRequestDTO);
        return userRequestDTO;
    }

    // convert LocationDTO to Location
    public User fromUserRequestDTOToUser(UserRequestDTO userRequestDTO) {
        User user = userRepository.findById(userRequestDTO.getId()).orElse(null);
        if (user == null) {
            user = new User();
        }
        BeanUtils.copyProperties(userRequestDTO, user);
        return user;
    }

    public SecretaryDTO fromUserToSecretaryDTO(User user) {

        SecretaryDTO secretaryDTO = new SecretaryDTO();
        BeanUtils.copyProperties(user, secretaryDTO);
        return secretaryDTO;
    }
}
