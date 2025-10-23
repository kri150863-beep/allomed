package com.api.allomed.web;

import java.util.Collections;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.api.allomed.dtos.users.UserRequestDTO;
import com.api.allomed.entities.User;
import com.api.allomed.exceptions.roles.RoleNotFoundException;
import com.api.allomed.exceptions.users.EmailAlreadyExistsException;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.exceptions.users.UsernameAlreadyExistsException;
import com.api.allomed.services.interfaces.UserService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/user")
@CrossOrigin
public class UserRestController {

    private final UserService userService;

    public UserRestController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/all")
    public Page<User> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return userService.findAllUsers(page, size);
    }

    @PostMapping
    public User create(@RequestBody User user)
            throws RoleNotFoundException, UsernameAlreadyExistsException, EmailAlreadyExistsException {
        return userService.createUser(user);
    }

    @PutMapping
    public UserRequestDTO editUser(@RequestBody User user) throws UserNotFoundException {
        return userService.editUser(user);
    }

    @GetMapping("/{id}")
    public UserRequestDTO getById(@PathVariable Long id) throws UserNotFoundException {
        return userService.findUserById(id);
    }

    @GetMapping("/username/{username}")
    public UserRequestDTO getByUsername(@PathVariable String username) throws UserNotFoundException {
        return userService.findUserByUsername(username);
    }

    @DeleteMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id) throws UserNotFoundException {
        return userService.deleteUser(id);
    }

    // ------------------ Gestion des utilisateurs ------------------ \\
    @GetMapping("/doctors")
    public Page<UserRequestDTO> findAllDoctors(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return userService.findAllDoctors(page, size);
    }

    @GetMapping("/secretaries")
    public Page<UserRequestDTO> findAllSecretaries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return userService.findAllSecretaries(page, size);
    }

    @GetMapping("/agents")
    public Page<UserRequestDTO> findAllAgents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return userService.findAllAgents(page, size);
    }

    @GetMapping("/patients")
    public Page<UserRequestDTO> findAllPatients(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return userService.findAllPatients(page, size);
    }

    @PatchMapping("/toggleEnabled/{id}")
    public ResponseEntity<Map<String, String>> toggleEnabled(@PathVariable Long id) throws UserNotFoundException {
        String res = userService.toggleUserEnabled(id);
        return ResponseEntity.ok(Collections.singletonMap("message", res));
    }

}
