package com.api.allomed.services.impl;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.api.allomed.entities.Role;
import com.api.allomed.enums.RoleEnum;
import com.api.allomed.exceptions.roles.RoleNotFoundException;
import com.api.allomed.repository.RoleRepository;
import com.api.allomed.services.interfaces.RoleService;

@Service
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    private static final Logger logger = LoggerFactory.getLogger(RoleServiceImpl.class);

    public RoleServiceImpl(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void init_roles() {
        for (RoleEnum roleEnum : RoleEnum.values()) {
            if (!roleRepository.existsByName(roleEnum)) {
                Role role = new Role(roleEnum);
                role.setCreatedAt(new Date());
                role.setUpdatedAt(new Date());
                roleRepository.save(role);
            }
        }

    }

    @Override
    public List<Role> findAllRoles() {

        logger.info("Fetching all roles from the repository.");
        List<Role> roles = roleRepository.findAllExceptAdmin();

        if (roles.isEmpty()) {
            logger.warn("No roles found in the repository.");
        } else {
            logger.info("Retrieved {} roles from the repository.", roles.size());
        }
        return roles;
    }

    @Override
    public Optional<Role> findByName(RoleEnum name) throws RoleNotFoundException {
        return roleRepository.findByName(name);
    }

    @Override
    public Role createRole(RoleEnum name) {

        logger.info("Attempting to create a new role with name '{}'.", name);
        Role newRole = roleRepository.save(new Role(name));

        logger.info("Successfully created and saved role with name '{}'.", name);
        return newRole;
    }
}
