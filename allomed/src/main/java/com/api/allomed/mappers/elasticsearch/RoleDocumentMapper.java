package com.api.allomed.mappers.elasticsearch;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.api.allomed.documents.RoleDocument;
import com.api.allomed.entities.Role;

@Component
public class RoleDocumentMapper {
    
    public RoleDocument fromRoleToRoleDocument(Role role) {
        if (role == null) {
            return null;
        }

        RoleDocument roleDocument = new RoleDocument();
        BeanUtils.copyProperties(role, roleDocument);
        roleDocument.setId(role.getId().toString());
        roleDocument.setOriginalId(role.getId().toString());
        roleDocument.setName(role.getName().name());

        return roleDocument;
    }
}
