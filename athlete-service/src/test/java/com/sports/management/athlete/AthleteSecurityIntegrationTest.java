package com.sports.management.athlete;
import com.sports.management.athlete.repository.AthleteRepository;
import com.sports.management.athlete.model.Athlete;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDate;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @ActiveProfiles("test") @AutoConfigureMockMvc
class AthleteSecurityIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired AthleteRepository repo;
    @Test void validatesJwtRoleAndOwnership()throws Exception{
        Athlete athlete=new Athlete(null,"Security Demo",LocalDate.of(2000,1,1),"MALE",null,"0912345678",null,"Vietnam",null,"QUALIFIED");
        athlete.setOwnerUsername("user01");
        Long id=repo.save(athlete).getId();
        String own=TestJwt.token("user01","USER",900),other=TestJwt.token("user02","USER",900);
        mvc.perform(get("/api/v1/athletes/"+id)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/athletes/"+id+"/eligibility")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/athletes/"+id+"/eligibility").header("Authorization",own))
            .andExpect(status().isOk()).andExpect(jsonPath("$.eligible").value(true)).andExpect(jsonPath("$.athleteId").value(id.intValue()));
        mvc.perform(get("/api/v1/athletes/"+id+"/eligibility").header("Authorization",other)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/athletes/"+id+"/eligibility?delayMs=5000").header("Authorization",own)).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/athletes/"+id).header("Authorization","Bearer invalid")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/athletes/"+id).header("Authorization",TestJwt.token("user01","USER",-60))).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/athletes/"+id).header("Authorization",own)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/athletes/"+id).header("Authorization",other)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/athletes").header("Authorization",own)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/athletes/"+id).header("Authorization",TestJwt.token("referee01","REFEREE",900))).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/athletes/"+id).header("Authorization",TestJwt.token("organizer01","ORGANIZER",900))).andExpect(status().isOk());
        mvc.perform(patch("/api/v1/athletes/"+id).header("Authorization",own).contentType("application/json").content("{\"healthStatus\":\"QUALIFIED\"}")).andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/athletes").header("Authorization",own).contentType("application/json")
            .content("{\"fullName\":\"Security New\",\"dateOfBirth\":\"2000-01-01\",\"gender\":\"MALE\",\"phone\":\"0912345678\",\"ownerUsername\":\"user02\",\"healthStatus\":\"QUALIFIED\"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.ownerUsername").value("user01")).andExpect(jsonPath("$.healthStatus").value("PENDING_REVIEW"));
    }
}
