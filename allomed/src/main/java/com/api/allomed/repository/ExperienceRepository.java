package com.api.allomed.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.api.allomed.entities.Experience;
import com.api.allomed.entities.User;

public interface ExperienceRepository extends JpaRepository<Experience, Long> {
    
    List<Experience> findByUserOrderByIdDesc(User user);
}
