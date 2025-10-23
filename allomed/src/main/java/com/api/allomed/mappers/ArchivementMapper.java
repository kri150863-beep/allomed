package com.api.allomed.mappers;

import com.api.allomed.entities.Achievement;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import com.api.allomed.dtos.AchievementDTO;

@Component
public class ArchivementMapper {
    
    // Convert Achievement to AchievementDTO
    public AchievementDTO fromArchivementToAchievementDTO(Achievement achievement) {

        AchievementDTO AchievementDTO = new AchievementDTO();
        BeanUtils.copyProperties(achievement, AchievementDTO);
        return AchievementDTO;
    }

}
