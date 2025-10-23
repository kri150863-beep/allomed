package com.api.allomed.web;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.allomed.entities.Role;
import com.api.allomed.enums.RoleEnum;
import com.api.allomed.exceptions.roles.RoleNotFoundException;
import com.api.allomed.services.interfaces.RoleService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/role")
@CrossOrigin
public class RoleRestController {

    private final RoleService roleService;

    public RoleRestController(RoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping("/all")
    public List<Role> getAllRoles() {
        return roleService.findAllRoles();
    }

    @GetMapping("/{name}")
    public Role getByName(@PathVariable RoleEnum name) throws RoleNotFoundException {
        return roleService.findByName(name)
        .orElseThrow(() -> new RoleNotFoundException("Role not found: " + name));
    }

}
