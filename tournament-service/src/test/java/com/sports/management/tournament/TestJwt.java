package com.sports.management.tournament;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.*;
import java.nio.file.*;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.util.*;

final class TestJwt {
    static String token(String subject,String role,long expiryOffset)throws Exception{
        byte[] der=Base64.getDecoder().decode(Files.readString(Path.of(System.getenv("TH5_PRIVATE_KEY_PATH"))).trim());
        var key=(RSAPrivateKey)KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(der));
        Instant now=Instant.now();
        SignedJWT jwt=new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.RS256).type(JOSEObjectType.JWT).build(),
            new JWTClaimsSet.Builder().subject(subject).issuer("sports-auth").audience("sports-api")
                .issueTime(Date.from(now.minusSeconds(3600))).notBeforeTime(Date.from(now.minusSeconds(3600)))
                .expirationTime(Date.from(now.plusSeconds(expiryOffset))).claim("role",role).build());
        jwt.sign(new RSASSASigner(key)); return "Bearer "+jwt.serialize();
    }
}
