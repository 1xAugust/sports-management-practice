package com.sports.management.athlete.repository;

import com.sports.management.athlete.model.Athlete;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AthleteRepository extends JpaRepository<Athlete, Long>, JpaSpecificationExecutor<Athlete> {
    Page<Athlete> findByFullNameContainingIgnoreCase(String fullName, Pageable pageable);
    Page<Athlete> findByGenderIgnoreCase(String gender, Pageable pageable);
    long countByGenderIgnoreCase(String gender);
}
