package com.api.allomed.documents;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(indexName = "users")
public class UserDocument {

    @Id
    private String id;
    
    @Field(type = FieldType.Keyword)    
    private String originalId;
    
    @Field(type = FieldType.Text)
    private String firstName;
    
    @Field(type = FieldType.Text)
    private String lastName;
    
    @Field(type = FieldType.Keyword)
    private String gender;
    
    @Field(type = FieldType.Date, format = DateFormat.date)
    private LocalDate birthdate;
    
    @Field(type = FieldType.Keyword)
    private String email;
    
    @Field(type = FieldType.Keyword)
    private String username;
        
    @Field(type = FieldType.Boolean)
    private Boolean enabled;
    
    @Field(type = FieldType.Keyword)
    private String phone;
    
    @Field(type = FieldType.Text, analyzer = "standard")
    private String bio;
    
    @Field(type = FieldType.Text)
    private String address;
    
    @Field(type = FieldType.Keyword)
    private String area;
    
    @Field(type = FieldType.Keyword)
    private String city;
    
    @Field(type = FieldType.Keyword)
    private String country;
    
    @Field(type = FieldType.Keyword)
    private String state;
    
    @Field(type = FieldType.Keyword)
    private String postcode;
    
    @Field(type = FieldType.Keyword)
    private String codeUHID;
    
    @Field(type = FieldType.Date, format = DateFormat.date_optional_time)
    private Date createdAt;
    
    @Field(type = FieldType.Date, format = DateFormat.date_optional_time)
    private Date updatedAt;
    
    // Flattened role information (instead of relationship)
    @Field(type = FieldType.Object)
    private RoleDocument roleDocument;
    
    // Flattened speciality information
    @Field(type = FieldType.Object)
    private SpecialityDocument specialityDocument;
    
    // Flattened file profile information
    @Field(type = FieldType.Object)
    private List<FileProfileDocument> fileProfileDocuments;
    
}
