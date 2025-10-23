package com.api.allomed.dtos;

import com.api.allomed.enums.MediaEnum;
import lombok.Data;

@Data
public class ImageDTO {

    private Long id;
    private String name;
    private String type;
    private MediaEnum media; // PROFILE_PICTURE, BANNER
    private byte[] image;

}
