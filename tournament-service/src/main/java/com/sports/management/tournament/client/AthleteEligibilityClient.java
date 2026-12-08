package com.sports.management.tournament.client;

import java.net.http.*;
import java.net.SocketTimeoutException;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AthleteEligibilityClient {
    private final RestClient rest;
    public AthleteEligibilityClient(@org.springframework.beans.factory.annotation.Qualifier("providerRestClientBuilder") RestClient.Builder builder,@Value("${services.athlete.url}") String url,
            @Value("${services.athlete.timeout-ms}") long timeout){
        var factory=new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(timeout)).build());
        factory.setReadTimeout(Duration.ofMillis(timeout));
        rest=builder.clone().baseUrl(url).requestFactory(factory).build();
    }
    public record Eligibility(Long athleteId,String ownerUsername,Boolean eligible){}
    public void requireEligible(Long athleteId,String username,String jwt,long delayMs,boolean malformed){
        Eligibility result;
        try {
            result=rest.get().uri("/api/v1/athletes/{id}/eligibility?delayMs={delay}&malformed={malformed}",athleteId,delayMs,malformed)
                    .headers(h->h.setBearerAuth(jwt)).retrieve().body(Eligibility.class);
        } catch(HttpClientErrorException.NotFound ex){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Athlete not found");
        } catch(HttpClientErrorException.Forbidden ex){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Athlete access forbidden");
        } catch(HttpClientErrorException.Unauthorized ex){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Athlete authentication rejected");
        } catch(ResourceAccessException ex){
            for(Throwable e=ex;e!=null;e=e.getCause())if(e instanceof HttpTimeoutException||e instanceof SocketTimeoutException)
                throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT,"Athlete Service timeout");
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Athlete Service unavailable");
        } catch(HttpServerErrorException.ServiceUnavailable ex){
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Athlete Service unavailable");
        } catch(RestClientException ex){
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Invalid Athlete Service response");
        }
        if(result==null||!athleteId.equals(result.athleteId())||!username.equals(result.ownerUsername())||result.eligible()==null)
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Invalid eligibility response");
        if(!result.eligible())throw new ResponseStatusException(HttpStatus.CONFLICT,"Athlete not qualified");
    }
}
