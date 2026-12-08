package com.sports.management.auth.service;
import com.sports.management.auth.model.UserAccount;
import com.sports.management.auth.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final TokenService tokens;
    private final String dummyHash;
    public AuthService(UserRepository users,PasswordEncoder encoder,TokenService tokens){
        this.users=users;this.encoder=encoder;this.tokens=tokens;
        this.dummyHash=encoder.encode(java.util.UUID.randomUUID().toString());
    }
    public Optional<String> login(String username,String password){
        if(password.getBytes(StandardCharsets.UTF_8).length>72)return Optional.empty();
        var account=users.findByUsername(username);
        boolean matches=encoder.matches(password,account.map(UserAccount::getPasswordHash).orElse(dummyHash));
        if(!matches||account.isEmpty()||!account.get().isActive())return Optional.empty();
        return Optional.of(tokens.issue(account.get().getUsername(),account.get().getRole()));
    }
}
