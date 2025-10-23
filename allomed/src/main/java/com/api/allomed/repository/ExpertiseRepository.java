package com.api.allomed.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.api.allomed.entities.Expertise;
import com.api.allomed.entities.User;

public interface ExpertiseRepository extends JpaRepository<Expertise, Long> {

    List<Expertise> findByUser(User user);
}
