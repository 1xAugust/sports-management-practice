package com.sports.management.tournament.controller;
import com.sports.management.tournament.model.Registration;
import com.sports.management.tournament.service.RegistrationService;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.net.URI;

@RestController
@RequestMapping("/api/v1/registrations")
public class RegistrationController {
    private final RegistrationService service;
    private final boolean labFaults;
    public RegistrationController(RegistrationService service,@Value("${th6.lab-faults:false}") boolean labFaults){this.service=service;this.labFaults=labFaults;}
    public record CreateRequest(@NotNull @Positive Long tournamentId,@NotNull @Positive Long athleteId){}
    @PostMapping public ResponseEntity<Registration> create(@Valid @RequestBody CreateRequest request,JwtAuthenticationToken auth,
            @RequestHeader(value="Idempotency-Key",required=false) String key,
            @RequestParam(defaultValue="0") long delayMs,@RequestParam(defaultValue="false") boolean malformed){
        if(delayMs<0||delayMs>10000||((delayMs>0||malformed)&&!labFaults))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid or disabled lab fault");
        var result=service.create(request.tournamentId(),request.athleteId(),auth.getName(),auth.getToken().getTokenValue(),key,delayMs,malformed);
        Registration r=result.registration();
        if(result.replay())return ResponseEntity.ok(r);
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
