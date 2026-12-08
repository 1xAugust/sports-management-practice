package com.sports.management.athlete.controller;

import com.sports.management.athlete.service.AthleteService;
import com.sports.management.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/athletes")
public class EligibilityController {
    private final AthleteService athletes;
    private final boolean labFaults;
    public EligibilityController(AthleteService athletes,@Value("${th6.lab-faults:false}") boolean labFaults){
        this.athletes=athletes;this.labFaults=labFaults;
    }
    public record Eligibility(Long athleteId,String ownerUsername,boolean eligible){}
    @GetMapping("/{id}/eligibility")
    public Eligibility eligibility(@PathVariable Long id,Authentication auth,
            @RequestParam(defaultValue="0") long delayMs,@RequestParam(defaultValue="false") boolean malformed)
            throws InterruptedException {
        if(delayMs<0||delayMs>10000||((delayMs>0||malformed)&&!labFaults))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid or disabled lab fault");
        var athlete=athletes.getAthleteForCaller(id,auth.getName(),true);
        if(athlete==null)throw new ResourceNotFoundException("Athlete not found");
        if(delayMs>0)Thread.sleep(delayMs);
        if(malformed)return new Eligibility(null,auth.getName(),true);
        return new Eligibility(athlete.getId(),athlete.getOwnerUsername(),"QUALIFIED".equals(athlete.getHealthStatus()));
    }
}
