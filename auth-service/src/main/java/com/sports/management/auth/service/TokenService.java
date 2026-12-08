package com.sports.management.auth.service;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.*;
import java.nio.file.*;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TokenService {
    private final RSAPrivateKey key;
    public TokenService(@Value("${security.private-key-path}") String path)throws Exception{
        byte[] bytes=Base64.getDecoder().decode(Files.readString(Path.of(path)).trim());
        key=(RSAPrivateKey)KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(bytes));
        if(key.getModulus().bitLength()<2048)throw new IllegalArgumentException("RSA key too short");
    }
    public String issue(String username,String role){
        Instant now=Instant.now();
        SignedJWT jwt=new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.RS256).type(JOSEObjectType.JWT).build(),
            new JWTClaimsSet.Builder().issuer("sports-auth").audience("sports-api").subject(username)
            .issueTime(Date.from(now)).notBeforeTime(Date.from(now)).expirationTime(Date.from(now.plusSeconds(900)))
            .jwtID(UUID.randomUUID().toString()).claim("role",role).build());
        try{jwt.sign(new RSASSASigner(key));return jwt.serialize();}
        catch(JOSEException ex){throw new IllegalStateException("Token issuance failed",ex);}
    }
}
