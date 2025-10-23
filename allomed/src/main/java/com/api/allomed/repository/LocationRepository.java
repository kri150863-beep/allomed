package com.api.allomed.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.api.allomed.entities.Location;
import com.api.allomed.entities.User;

public interface LocationRepository extends JpaRepository<Location, Long> {
    
    List<Location> findByUserOrderByIdDesc(User user);
}
