package com.sports.management.tournament.config;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.*;
import org.springframework.web.client.RestClient;
@Configuration
public class DiscoveryConfig {
    @Bean("providerRestClientBuilder") @Profile("!test") @LoadBalanced
    RestClient.Builder discoveryBuilder(){return RestClient.builder();}
    @Bean("providerRestClientBuilder") @Profile("test")
    RestClient.Builder testBuilder(){return RestClient.builder();}
}
