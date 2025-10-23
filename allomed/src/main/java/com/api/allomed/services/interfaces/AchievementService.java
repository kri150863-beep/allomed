package com.api.allomed.services.interfaces;

import java.util.List;

import com.api.allomed.dtos.AchievementDTO;
import com.api.allomed.entities.Achievement;
import com.api.allomed.exceptions.ArchivementNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;

public interface AchievementService {
    
    List<AchievementDTO> getAchievementsUser(Long userId) throws UserNotFoundException;

    AchievementDTO getById(Long id) throws ArchivementNotFoundException;

    AchievementDTO create(Achievement achievement);

    AchievementDTO udpate(Achievement achievement);

    String delete(Long id);
}
