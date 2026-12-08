package com.sports.management.match.client;
import com.sports.management.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;
import java.net.http.HttpClient;
import java.net.http.HttpTimeoutException;
import java.net.SocketTimeoutException;
import java.time.Duration;
import java.util.Map;
@Component
public class TournamentClient {
    private final RestClient tournamentRestClient;
    private final String serviceKey;
    public TournamentClient(@Value("${services.tournament.url}") String url, @Value("${services.tournament.timeout-ms}") long timeout, @Value("${security.service-key}") String serviceKey) {
        this.serviceKey = serviceKey;
        if (serviceKey.length() < 32) throw new IllegalArgumentException("Service credential too short");
        var factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(Duration.ofMillis(timeout)).build());
        factory.setReadTimeout(Duration.ofMillis(timeout));
        tournamentRestClient = RestClient.builder().baseUrl(url).requestFactory(factory).build();
    }
    public Map<String,Object> getTournamentById(Long id, long delayMs) {
        try {
            return tournamentRestClient.get().uri("/internal/tournaments/{id}?delayMs={delay}", id, delayMs).header("X-Service-Key", serviceKey).retrieve()
                .body(new ParameterizedTypeReference<Map<String,Object>>() {});
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Tournament not found with id: " + id);
        } catch (ResourceAccessException ex) {
            for (Throwable t = ex; t != null; t = t.getCause()) {
                if (t instanceof HttpTimeoutException || t instanceof SocketTimeoutException)
                    throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "Tournament Service timeout", ex);
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Tournament Service is unavailable", ex);
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid response from Tournament Service", ex);
        }
    }
}
