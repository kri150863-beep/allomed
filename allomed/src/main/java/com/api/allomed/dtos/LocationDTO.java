package com.api.allomed.dtos;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LocationDTO {

    private Long id;
    private String name;
    private String houseNum;
    private String area;
    private String district;
    private String state;
    private String postCode;
    private String country;
    private Double latitude;
    private Double longitude;
    // days attribute to hold the day of the week and availability
    private Map<String, Boolean> days;
}
