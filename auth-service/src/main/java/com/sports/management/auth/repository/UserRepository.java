package com.sports.management.auth.repository;
import com.sports.management.auth.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface UserRepository extends JpaRepository<UserAccount,Long>{
    Optional<UserAccount> findByUsername(String username);
}
