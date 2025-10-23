package com.api.allomed.services.interfaces;

import java.util.List;
import java.util.Optional;

import com.api.allomed.entities.Role;
import com.api.allomed.enums.RoleEnum;
import com.api.allomed.exceptions.roles.RoleNotFoundException;

public interface RoleService {
    
    List<Role> findAllRoles();
    Optional<Role> findByName(RoleEnum name) throws RoleNotFoundException;
    Role createRole(RoleEnum name);

    // seed the roles
    void init_roles();
}
