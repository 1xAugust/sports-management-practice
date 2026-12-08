package com.sports.management.tournament.repository;
import com.sports.management.tournament.model.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
public interface RegistrationRepository extends JpaRepository<Registration,Long>{ boolean existsByTournament_Id(Long id); }
