package edu.campus.gongkao.security;

import edu.campus.gongkao.entity.UserEntity;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey key; private final long expirationHours;
    public JwtService(@Value("${app.jwt.secret}") String secret,@Value("${app.jwt.expiration-hours:24}") long expirationHours) { key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));this.expirationHours=expirationHours; }
    public String issue(UserEntity u) { Instant now=Instant.now();return Jwts.builder().subject(u.email).claim("uid",u.id).claim("role",u.role).claim("tv",u.tokenVersion==null?0:u.tokenVersion).issuedAt(Date.from(now)).expiration(Date.from(now.plusSeconds(expirationHours*3600))).signWith(key).compact(); }
    public Claims parse(String token) { return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload(); }
}
