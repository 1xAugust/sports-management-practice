package com.sports.management.tournament.controller;
import com.sports.management.tournament.model.Registration;
import com.sports.management.tournament.service.RegistrationService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.net.URI;

@RestController
@RequestMapping("/api/v1/registrations")
public class RegistrationController {
    private final RegistrationService service;
    public RegistrationController(RegistrationService service){this.service=service;}
    public record CreateRequest(@NotNull @Positive Long tournamentId){}
    @PostMapping public ResponseEntity<Registration> create(@Valid @RequestBody CreateRequest request,Authentication auth){
        Registration r=service.create(request.tournamentId(),auth.getName());
        return ResponseEntity.created(URI.create("/api/v1/registrations/"+r.getId())).body(r);
    }
    @GetMapping("/{id}") public Registration read(@PathVariable Long id,Authentication auth){
        boolean staff=auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_ADMIN")||a.getAuthority().equals("ROLE_ORGANIZER"));
        return service.read(id,auth.getName(),staff);
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> cancel(@PathVariable Long id,Authentication auth){
        service.cancel(id,auth.getName());return ResponseEntity.noContent().build();
    }
    @PostMapping("/{id}/confirm") public Registration confirm(@PathVariable Long id){return service.confirm(id);}
}
