package com.sports.management.auth.controller;
import com.sports.management.auth.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth){this.auth=auth;}
    public record LoginRequest(@NotBlank @Size(max=100) String username,@NotBlank @Size(max=72) String password){}
    @PostMapping("/login") public ResponseEntity<Map<String,Object>> login(@Valid @RequestBody LoginRequest req){
        return auth.login(req.username(),req.password())
            .map(t->ResponseEntity.ok().header("Cache-Control","no-store").<Map<String,Object>>body(Map.of("accessToken",t,"tokenType","Bearer","expiresIn",900)))
            .orElseGet(()->ResponseEntity.status(401).header("Cache-Control","no-store").body(Map.of("status",401,"message","Invalid credentials")));
    }
}
