package com.sports.management.tournament.config;

import java.nio.file.*;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.time.Duration;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.SecurityFilterChain;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class Th5SecurityConfig {
    @Bean JwtDecoder jwtDecoder(@Value("${security.public-key-path}") String path) throws Exception {
        byte[] der = Base64.getDecoder().decode(Files.readString(Path.of(path)).trim());
        RSAPublicKey key = (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(der));
        if (key.getModulus().bitLength() < 2048) throw new IllegalArgumentException("RSA key too short");
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(key).signatureAlgorithm(SignatureAlgorithm.RS256).build();
        OAuth2TokenValidator<Jwt> claims = jwt -> {
            String role = jwt.getClaimAsString("role");
            if (jwt.getExpiresAt() == null || jwt.getSubject() == null || jwt.getSubject().isBlank()
                    || jwt.getAudience() == null || !jwt.getAudience().contains("sports-api")
                    || role == null || !Set.of("ADMIN","ORGANIZER","REFEREE","USER").contains(role)) {
                return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token","Invalid token claims",null));
            }
            return OAuth2TokenValidatorResult.success();
        };
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(new JwtTimestampValidator(Duration.ZERO),
                new JwtIssuerValidator("sports-auth"), claims));
        return decoder;
    }

    @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> List.of(
                new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + jwt.getClaimAsString("role"))));
        var entry = (org.springframework.security.web.AuthenticationEntryPoint) (req,res,ex) -> {
            res.setHeader("WWW-Authenticate","Bearer");
            error(res,401,"Unauthorized");
        };
        var denied = (org.springframework.security.web.access.AccessDeniedHandler) (req,res,ex) -> error(res,403,"Forbidden");
        http.csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(e -> e.authenticationEntryPoint(entry).accessDeniedHandler(denied))
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.GET, "/actuator/health", "/actuator/info").permitAll()
                .requestMatchers("/v3/api-docs/**","/swagger-ui/**","/swagger-ui.html").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/instance-info").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/tournaments", "/api/tournaments/{id}").permitAll()
                .requestMatchers(HttpMethod.GET, "/internal/tournaments/{id}").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/tournaments").hasAnyRole("ADMIN","ORGANIZER")
                .requestMatchers(HttpMethod.PUT, "/api/tournaments/{id}").hasAnyRole("ADMIN","ORGANIZER")
                .requestMatchers(HttpMethod.DELETE, "/api/tournaments/{id}").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/v1/registrations").hasRole("USER")
                .requestMatchers(HttpMethod.GET, "/api/v1/registrations/{id}").hasAnyRole("USER","ADMIN","ORGANIZER")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/registrations/{id}").hasRole("USER")
                .requestMatchers(HttpMethod.POST, "/api/v1/registrations/{id}/confirm").hasAnyRole("ADMIN","ORGANIZER")
                .anyRequest().denyAll())
            .oauth2ResourceServer(o -> o.authenticationEntryPoint(entry).accessDeniedHandler(denied)
                .jwt(j -> j.jwtAuthenticationConverter(converter)));
        return http.build();
    }

    private static void error(HttpServletResponse res,int status,String message) throws java.io.IOException {
        res.setStatus(status);
        res.setContentType("application/json");
        res.getWriter().write("{\"status\":"+status+",\"message\":\""+message+"\"}");
    }
}
