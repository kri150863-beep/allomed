package com.api.allomed.repository;

import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.api.allomed.entities.Availability;
import com.api.allomed.entities.Day;
import com.api.allomed.entities.Location;

public interface AvailabilityRepository extends JpaRepository<Availability, Long> {

        List<Availability> findByLocationAndDayOrderByIdDesc(Location location, Day day);

        @Query("SELECT COUNT(a) > 0 FROM Availability a " +
                        "WHERE a.location = :location AND a.day = :day " +
                        "AND (a.startTime < :endTime AND a.endTime > :startTime) " +
                        "AND (:id IS NULL OR a.id <> :id)")
        boolean existsConflictingAvailability(
                        @Param("location") Location location,
                        @Param("day") Day day,
                        @Param("startTime") LocalTime startTime,
                        @Param("endTime") LocalTime endTime,
                        @Param("id") Long id);

}
