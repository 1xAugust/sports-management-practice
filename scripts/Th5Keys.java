import java.nio.file.*;
import java.security.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.time.Instant;

class Th5Keys {
    public static void main(String[] args)throws Exception{
        Path dir=Path.of(".th5-local"); Files.createDirectories(dir);
        Path prv=dir.resolve("private.key"), pub=dir.resolve("public.key"), svc=dir.resolve("service.key"), pwd=dir.resolve("demo-password.txt");
        if(Files.exists(prv)!=Files.exists(pub))throw new IllegalStateException("Incomplete key pair; restore or move both key files");
        if(!Files.exists(prv)){
            var gen=KeyPairGenerator.getInstance("RSA");gen.initialize(2048);var pair=gen.generateKeyPair();
            Files.writeString(prv,Base64.getEncoder().encodeToString(pair.getPrivate().getEncoded()),StandardOpenOption.CREATE_NEW);
            Files.writeString(pub,Base64.getEncoder().encodeToString(pair.getPublic().getEncoded()),StandardOpenOption.CREATE_NEW);
        }
        SecureRandom random=new SecureRandom();
        if(!Files.exists(svc)){byte[] bytes=new byte[32];random.nextBytes(bytes);Files.writeString(svc,Base64.getUrlEncoder().withoutPadding().encodeToString(bytes),StandardOpenOption.CREATE_NEW);}
        if(!Files.exists(pwd)){byte[] bytes=new byte[18];random.nextBytes(bytes);Files.writeString(pwd,Base64.getUrlEncoder().withoutPadding().encodeToString(bytes),StandardOpenOption.CREATE_NEW);}
        // Offline expired-token fixture: no endpoint capable of issuing arbitrary claims.
        long now=Instant.now().getEpochSecond();
        var enc=Base64.getUrlEncoder().withoutPadding();
        String h=enc.encodeToString("{\"alg\":\"RS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String p=enc.encodeToString(("{\"iss\":\"sports-auth\",\"aud\":[\"sports-api\"],\"sub\":\"user01\",\"role\":\"USER\",\"iat\":"+(now-1800)+",\"nbf\":"+(now-1800)+",\"exp\":"+(now-900)+"}").getBytes(StandardCharsets.UTF_8));
        var key=KeyFactory.getInstance("RSA").generatePrivate(new java.security.spec.PKCS8EncodedKeySpec(Base64.getDecoder().decode(Files.readString(prv).trim())));
        Signature signature=Signature.getInstance("SHA256withRSA");signature.initSign(key);signature.update((h+"."+p).getBytes(StandardCharsets.US_ASCII));
        Files.writeString(dir.resolve("expired-token.txt"),h+"."+p+"."+enc.encodeToString(signature.sign()));
        System.out.println("TH5 local keys and expired fixture ready. Never commit .th5-local.");
    }
}
