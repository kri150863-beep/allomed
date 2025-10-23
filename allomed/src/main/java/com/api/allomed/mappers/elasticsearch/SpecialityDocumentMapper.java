package com.api.allomed.mappers.elasticsearch;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.api.allomed.documents.SpecialityDocument;
import com.api.allomed.entities.Speciality;

@Component
public class SpecialityDocumentMapper {
    
    public SpecialityDocument fromSpecialityToSpecialityDocument(Speciality speciality) {
        if (speciality == null) {
            System.out.println("speciality is null");
            return null;
        }
        
        SpecialityDocument specialityDocument = new SpecialityDocument();
        BeanUtils.copyProperties(speciality, specialityDocument);
        specialityDocument.setId(speciality.getId().toString());
        specialityDocument.setOriginalId(speciality.getId().toString());
        specialityDocument.setName(speciality.getName().name());
        return specialityDocument;
    }
}
