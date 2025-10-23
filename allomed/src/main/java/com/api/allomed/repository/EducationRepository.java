package com.api.allomed.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.api.allomed.entities.Education;
import com.api.allomed.entities.User;

public interface EducationRepository extends JpaRepository<Education, Long> {
    
    List<Education> findByUserOrderByIdDesc(User user);
}
