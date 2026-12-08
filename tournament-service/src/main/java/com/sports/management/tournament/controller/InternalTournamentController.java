package com.sports.management.tournament.controller;
import com.sports.management.tournament.model.Tournament;
import com.sports.management.tournament.service.TournamentService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@RestController
@RequestMapping("/internal/tournaments")
public class InternalTournamentController {
    private final TournamentService service;
    private final byte[] credential;
    @Value("${eureka.instance.instance-id}") private String instanceId;
    public InternalTournamentController(TournamentService service, @Value("${security.service-key}") String key) {
        this.service=service;
        if(key.length()<32) throw new IllegalArgumentException("Service credential too short");
        this.credential=key.getBytes(StandardCharsets.UTF_8);
    }
    @GetMapping("/{id}")
    public org.springframework.http.ResponseEntity<Tournament> get(@PathVariable Long id,@RequestHeader(value="X-Service-Key",required=false) String supplied,
                          @RequestParam(defaultValue="0") long delayMs) throws InterruptedException {
        if(supplied==null || !MessageDigest.isEqual(credential,supplied.getBytes(StandardCharsets.UTF_8)))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid service credential");
        if(delayMs<0 || delayMs>10000) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid delay");
        if(delayMs>0) Thread.sleep(delayMs);
        return org.springframework.http.ResponseEntity.ok().header("X-Instance-Id",instanceId).body(service.getTournamentById(id));
    }
}
