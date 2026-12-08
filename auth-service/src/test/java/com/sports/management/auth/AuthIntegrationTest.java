package com.sports.management.auth;
import com.sports.management.auth.repository.UserRepository;
import com.nimbusds.jwt.SignedJWT;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import java.nio.file.*;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.regex.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class AuthIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;
    @Value("${security.demo-password}") String password;
    private String login(String username,String pwd,int status)throws Exception{
        return mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                .content("{\"username\":\""+username+"\",\"password\":\""+pwd+"\"}"))
            .andExpect(status().is(status)).andReturn().getResponse().getContentAsString();
    }
    @Test void validLoginProducesSignedExpiringJwtAndBcryptHash()throws Exception{
        String response=login("user01",password,200);
        Matcher m=Pattern.compile("\"accessToken\"\\s*:\\s*\"([^\"]+)\"").matcher(response);
        assertTrue(m.find());
        SignedJWT jwt=SignedJWT.parse(m.group(1));
        byte[] der=Base64.getDecoder().decode(Files.readString(Path.of(System.getenv("TH5_PUBLIC_KEY_PATH"))).trim());
        RSAPublicKey key=(RSAPublicKey)KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(der));
        assertTrue(jwt.verify(new RSASSAVerifier(key)));
        assertEquals("user01",jwt.getJWTClaimsSet().getSubject());
        assertEquals("sports-auth",jwt.getJWTClaimsSet().getIssuer());
        assertEquals("USER",jwt.getJWTClaimsSet().getStringClaim("role"));
        assertEquals(900000,jwt.getJWTClaimsSet().getExpirationTime().getTime()-jwt.getJWTClaimsSet().getIssueTime().getTime());
        String hash=users.findByUsername("user01").orElseThrow().getPasswordHash();
        assertTrue(hash.startsWith("$2")); assertTrue(encoder.matches(password,hash));assertNotEquals(password,hash);
    }
    @Test void wrongUnknownDisabledHaveSame401()throws Exception{
        String wrong=login("user01","wrong-password",401);
        assertEquals(wrong,login("nonexistent",password,401));
        assertEquals(wrong,login("disabled01",password,401));
    }
    @Test void invalidRequestIs400()throws Exception{
        mvc.perform(post("/api/v1/auth/login").contentType("application/json").content("{}")).andExpect(status().isBadRequest());
    }
}
