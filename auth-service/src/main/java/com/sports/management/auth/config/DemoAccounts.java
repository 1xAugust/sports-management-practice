package com.sports.management.auth.config;
import com.sports.management.auth.model.UserAccount;
import com.sports.management.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Configuration
public class DemoAccounts {
    @Bean CommandLineRunner seed(UserRepository users,PasswordEncoder encoder,@Value("${security.demo-password}") String password){
        return args->{
            if(password.isBlank())return;
            if(password.length()<12||password.getBytes(StandardCharsets.UTF_8).length>72)
                throw new IllegalArgumentException("Demo password must be at least 12 characters and at most 72 UTF-8 bytes");
            Map<String,String> roles=Map.of("user01","USER","user02","USER","organizer01","ORGANIZER","referee01","REFEREE","admin01","ADMIN","disabled01","USER");
            roles.forEach((username,role)->{
                if(users.findByUsername(username).isEmpty())users.save(new UserAccount(username,encoder.encode(password),role,!username.equals("disabled01")));
            });
        };
    }
}
