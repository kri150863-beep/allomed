package com.api.allomed.services.impl;

import java.util.Date;
import java.util.List;

import com.api.allomed.entities.Achievement;
import com.api.allomed.helpers.Showlog;
import org.springframework.stereotype.Service;

import com.api.allomed.dtos.AchievementDTO;
import com.api.allomed.entities.User;
import com.api.allomed.exceptions.ArchivementNotFoundException;
import com.api.allomed.exceptions.users.UserNotFoundException;
import com.api.allomed.mappers.ArchivementMapper;
import com.api.allomed.repository.AchievementRepository;
import com.api.allomed.repository.UserRepository;
import com.api.allomed.services.interfaces.AchievementService;

@Service
public class AchievementServiceImpl implements AchievementService {

    private final AchievementRepository AchievementRepository;

    private final UserRepository userRepository;

    private final ArchivementMapper archivementMapper;

    public AchievementServiceImpl(AchievementRepository AchievementRepository, UserRepository userRepository,
            ArchivementMapper archivementMapper) {
        this.AchievementRepository = AchievementRepository;
        this.userRepository = userRepository;
        this.archivementMapper = archivementMapper;
    }

    @Override
    public List<AchievementDTO> getAchievementsUser(Long userId) throws UserNotFoundException {

        showlog("Fetching user with ID '{}'.", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    showlog("User with ID '{}' not found.", userId);
                    return new UserNotFoundException("User not found");
                });

        showlog("Fetching achievements for user '{}'.", user.getEmail());
        List<Achievement> achievements = AchievementRepository.findByUserOrderByIdDesc(user);

        if (achievements.isEmpty()) {
            showlog("No achievements found for user '{}'.", user.getEmail());
        }

        List<AchievementDTO> achievementDTOs = achievements.stream()
                .map(archivementMapper::fromArchivementToAchievementDTO)
                .toList();
        showlog("Found {} achievements for user '{}'.", achievementDTOs.size(), user.getEmail());

        return achievementDTOs;
    }

    @Override
    public AchievementDTO getById(Long id) throws ArchivementNotFoundException {

        showlog("Fetching achievement with ID '{}'.", id);
        Achievement achievement = AchievementRepository.findById(id)
                .orElseThrow(() -> {
                    showlog("Achievement with ID '{}' not found.", id);
                    return new ArchivementNotFoundException("Achievement not found");
                });

        showlog("Successfully fetched achievement with ID '{}'.", id);
        return archivementMapper.fromArchivementToAchievementDTO(achievement);
    }

    @Override
    public AchievementDTO create(Achievement achievement) {

        showlog("Fetching user with ID '{}'.", achievement.getId());
        userRepository.findById(achievement.getUser().getId())
                .orElseThrow(() -> {
                    showlog("User with ID '{}' not found.", achievement.getId());
                    return new UserNotFoundException("User not found");
                });

        showlog("Saving achievement with ID '{}'.", achievement.getId());
        achievement.setCreatedAt(new Date());
        achievement.setUpdatedAt(new Date());
        AchievementRepository.save(achievement);
        showlog("Achievement with ID '{}' successfully saved.", achievement.getId());

        AchievementDTO AchievementDTO = archivementMapper.fromArchivementToAchievementDTO(achievement);
        showlog("Mapped achievement to AchievementDTO for ID '{}'.", achievement.getId());

        return AchievementDTO;
    }

    @Override
    public AchievementDTO udpate(Achievement achievement) {

        showlog("Saving achievement with ID '{}'.", achievement.getId());
        achievement.setUpdatedAt(new Date());
        AchievementRepository.save(achievement);
        showlog("Achievement with ID '{}' successfully saved.", achievement.getId());

        AchievementDTO AchievementDTO = archivementMapper.fromArchivementToAchievementDTO(achievement);
        showlog("Mapped achievement with ID '{}' to AchievementDTO.", achievement.getId());

        return AchievementDTO;
    }

    @Override
    public String delete(Long id) {

        showlog("Attempting to delete achievement with ID '{}'.", id);
        AchievementRepository.deleteById(id);
        showlog("Achievement with ID '{}' deleted successfully.", id);

        return "Achievement deleted successfully";
    }

    private void showlog(String message, Object... args) {
        Showlog.show(AchievementServiceImpl.class, message, args);
    }
}
