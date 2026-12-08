package com.sports.management.tournament.repository;
import com.sports.management.tournament.model.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface RegistrationRepository extends JpaRepository<Registration,Long>{
    boolean existsByTournament_Id(Long id);
    Optional<Registration> findByOwnerUsernameAndRequestKey(String ownerUsername,String requestKey);
    boolean existsByAthleteIdAndTournament_Id(Long athleteId,Long tournamentId);
}
