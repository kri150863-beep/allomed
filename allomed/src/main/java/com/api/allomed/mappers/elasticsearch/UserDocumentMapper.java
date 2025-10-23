package com.api.allomed.mappers.elasticsearch;

import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.api.allomed.documents.FileProfileDocument;
import com.api.allomed.documents.UserDocument;
import com.api.allomed.entities.User;
import com.api.allomed.repositoryElasticsearch.FileProfileDocumentRepository;

@Component
public class UserDocumentMapper {

    private final RoleDocumentMapper roleDocumentMapper;
    private final SpecialityDocumentMapper specialityDocumentMapper;
    private final FileProfileDocumentRepository fileProfileDocumentRepository;

    public UserDocumentMapper(RoleDocumentMapper roleDocumentMapper,
            SpecialityDocumentMapper specialityDocumentMapper,
            FileProfileDocumentRepository fileProfileDocumentRepository) {
        this.roleDocumentMapper = roleDocumentMapper;
        this.specialityDocumentMapper = specialityDocumentMapper;
        this.fileProfileDocumentRepository = fileProfileDocumentRepository;
    }

    public UserDocument fromUserToUserDocument(User user) {
        if (user == null) {
            return null;
        }
        UserDocument userDocument = new UserDocument();

        BeanUtils.copyProperties(user, userDocument);
        userDocument.setId(user.getId().toString());
        userDocument.setOriginalId(user.getId().toString());
        userDocument.setGender(user.getGender().name());
        userDocument.setRoleDocument(
                user.getRole() != null
                        ? roleDocumentMapper.fromRoleToRoleDocument(user.getRole())
                        : null);

        userDocument.setSpecialityDocument(
                user.getSpeciality() != null
                        ? specialityDocumentMapper.fromSpecialityToSpecialityDocument(user.getSpeciality())
                        : null);

        List<FileProfileDocument> fileProfileDocuments = fileProfileDocumentRepository
                .findByUserId(user.getId().toString());
        userDocument.setFileProfileDocuments(
                !fileProfileDocuments.isEmpty() ? fileProfileDocuments : null);
        return userDocument;
    }
}
