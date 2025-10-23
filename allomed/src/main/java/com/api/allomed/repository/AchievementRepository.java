package com.api.allomed.repository;

import java.util.List;

import com.api.allomed.entities.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;

import com.api.allomed.entities.User;

public interface AchievementRepository extends JpaRepository<Achievement, Long> {
    
    List<Achievement> findByUserOrderByIdDesc(User user);
}
