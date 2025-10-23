package com.api.allomed.mappers.elasticsearch;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.api.allomed.documents.FileProfileDocument;
import com.api.allomed.entities.FileProfile;

@Component
public class FileProfileDocumentMapper {

    public FileProfileDocument fromFileProfileToFileProfileDocument(FileProfile fileProfile) {
        if (fileProfile == null) {
            return null;
        }
        FileProfileDocument fileProfileDocument = new FileProfileDocument();
        BeanUtils.copyProperties(fileProfile, fileProfileDocument);
        fileProfileDocument.setId(fileProfile.getId().toString());
        fileProfileDocument.setOriginalId(fileProfile.getId().toString());
        fileProfileDocument.setUserId(fileProfile.getUser().getId());
        fileProfileDocument.setMedia(fileProfile.getMedia().name());
        return fileProfileDocument;
    }
}   
