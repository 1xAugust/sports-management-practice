package com.sports.management.tournament;
import com.sports.management.tournament.model.Tournament;
import com.sports.management.tournament.model.Registration;
import com.sports.management.tournament.repository.TournamentRepository;
import com.sports.management.tournament.repository.RegistrationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDate;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @ActiveProfiles("test") @AutoConfigureMockMvc
class TournamentSecurityIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired TournamentRepository tournaments;
    @Autowired RegistrationRepository registrations;
    @Value("${security.service-key}") String serviceKey;
    @Test void publicCatalogInternalCredentialAndRegistrationPolicy()throws Exception{
        Tournament t=tournaments.save(new Tournament(null,"Security Cup","Demo",LocalDate.of(2026,12,1),LocalDate.of(2026,12,31),"Ha Noi",LocalDate.of(2026,11,1),LocalDate.of(2026,11,30),"OPEN"));
        Registration r=registrations.save(new Registration("user01",t));
        Long id=r.getId(),tid=t.getId();
        String u=TestJwt.token("user01","USER",900),other=TestJwt.token("user02","USER",900),org=TestJwt.token("organizer01","ORGANIZER",900);
        mvc.perform(get("/api/tournaments")).andExpect(status().isOk());
        mvc.perform(get("/internal/tournaments/"+tid)).andExpect(status().isUnauthorized());
        mvc.perform(get("/internal/tournaments/"+tid).header("Authorization",u)).andExpect(status().isUnauthorized());
        mvc.perform(get("/internal/tournaments/"+tid).header("X-Service-Key",serviceKey)).andExpect(status().isOk());
        mvc.perform(post("/api/v1/registrations").contentType("application/json").content("{\"tournamentId\":"+tid+"}")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/registrations").header("Authorization",u).contentType("application/json").content("{}")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/registrations").header("Authorization",u).contentType("application/json").content("{\"tournamentId\":"+tid+"}")).andExpect(status().isCreated()).andExpect(jsonPath("$.ownerUsername").value("user01"));
        mvc.perform(get("/api/v1/registrations/"+id).header("Authorization",u)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/registrations/"+id).header("Authorization",other)).andExpect(status().isForbidden());
        mvc.perform(delete("/api/v1/registrations/"+id).header("Authorization",other)).andExpect(status().isForbidden());
        mvc.perform(put("/api/tournaments/"+tid).header("Authorization",u).contentType("application/json").content("{}")).andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/registrations/"+id+"/confirm").header("Authorization",org)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CONFIRMED"));
        mvc.perform(delete("/api/v1/registrations/"+id).header("Authorization",u)).andExpect(status().isConflict());
        Registration pending=registrations.save(new Registration("user02",t));
        mvc.perform(delete("/api/v1/registrations/"+pending.getId()).header("Authorization",other)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/registrations/"+pending.getId()).header("Authorization",other)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELLED"));
    }
}
