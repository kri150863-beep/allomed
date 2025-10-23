package com.api.allomed.dtos.search;

import lombok.Data;

@Data
public class SearchRequest {

    private String userEmail;
    private String query;
    private String location;
    private String speciality;
}
