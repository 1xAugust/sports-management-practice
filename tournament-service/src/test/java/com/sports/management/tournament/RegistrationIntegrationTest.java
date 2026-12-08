package com.sports.management.tournament;

import com.sports.management.tournament.model.Tournament;
import com.sports.management.tournament.repository.*;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @ActiveProfiles("test") @AutoConfigureMockMvc
class RegistrationIntegrationTest {
    static final HttpServer provider;
    static volatile String expectedToken;
    static volatile int calls;
    static {
        try{
            provider=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
            provider.setExecutor(Executors.newCachedThreadPool(r->{Thread t=new Thread(r);t.setDaemon(true);return t;}));
            provider.createContext("/api/v1/athletes/",e->{
                calls++;
                String id=e.getRequestURI().getPath().split("/")[4];
                int status=200;
                String body="{\"athleteId\":"+id+",\"ownerUsername\":\"user01\",\"eligible\":true}";
                if(!java.util.Objects.equals(expectedToken,e.getRequestHeaders().getFirst("Authorization")))status=401;
                else if(id.equals("102"))body=body.replace("true","false");
                else if(id.equals("103"))status=404;
                else if(id.equals("104"))status=403;
                else if(id.equals("105"))body="{}";
                else if(id.equals("106"))status=503;
                else if(id.equals("107")){try{Thread.sleep(4500);}catch(InterruptedException ignored){Thread.currentThread().interrupt();}}
                byte[] bytes=body.getBytes(StandardCharsets.UTF_8);
                e.getResponseHeaders().set("Content-Type","application/json");
                try{e.sendResponseHeaders(status,bytes.length);e.getResponseBody().write(bytes);}finally{e.close();}
            });
            provider.start();
        }catch(Exception e){throw new ExceptionInInitializerError(e);}
    }
    @DynamicPropertySource static void properties(DynamicPropertyRegistry r){
        r.add("services.athlete.url",()->"http://127.0.0.1:"+provider.getAddress().getPort());
        r.add("services.athlete.timeout-ms",()->2000);
    }
    @AfterAll static void stop(){provider.stop(0);}
    @Autowired MockMvc mvc;
    @Autowired TournamentRepository tournaments;
    @Autowired RegistrationRepository registrations;
    @Test void realHttpConsumerValidatesDataAndPreventsDuplicateWrites()throws Exception{
        LocalDate now=LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        Long tid=tournaments.save(new Tournament(null,"TH6 Test","",now.plusDays(2),now.plusDays(3),"Ha Noi",now.minusDays(1),now.plusDays(1),"OPEN")).getId();
        expectedToken=TestJwt.token("user01","USER",900);
        long before=registrations.count();
        send(tid,101,"test-success",201);
        int called=calls;
        send(tid,101,"test-success",200);
        assertEquals(called,calls);
        assertEquals(before+1,registrations.count());
        send(tid,102,"test-success",409);
        send(tid,101,"test-duplicate",409);
        send(tid,102,"test-pending",409);
        send(tid,103,"test-missing",404);
        send(tid,104,"test-forbidden",403);
        send(tid,105,"test-invalid",502);
        send(tid,106,"test-unavailable",503);
        send(tid,107,"test-timeout",504);
        assertEquals(before+1,registrations.count());
    }
    private void send(Long tid,long athlete,String key,int expected)throws Exception{
        mvc.perform(post("/api/v1/registrations").header("Authorization",expectedToken)
            .header("Idempotency-Key",key).contentType("application/json")
            .content("{\"tournamentId\":"+tid+",\"athleteId\":"+athlete+"}")).andExpect(status().is(expected));
    }
}
