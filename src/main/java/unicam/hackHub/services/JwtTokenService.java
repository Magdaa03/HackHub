package unicam.hackHub.services;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import unicam.hackHub.entities.security.TokenRevoca;
import unicam.hackHub.entities.utente.Utente;
import unicam.hackHub.repositories.TokenRevocationRepository;

@Service
public class JwtTokenService {

    private final SecretKey signingKey;
    private final long durataSecondi;
    private final TokenRevocationRepository tokenRevocationRepository;

    public JwtTokenService(
            @Value("${hackhub.jwt.secret}") String secret,
            @Value("${hackhub.jwt.durata-secondi:3600}") long durataSecondi,
            TokenRevocationRepository tokenRevocationRepository) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.durataSecondi = durataSecondi;
        this.tokenRevocationRepository = tokenRevocationRepository;
    }

    public String creaToken(Utente utente) {
        Instant adesso = Instant.now();
        return Jwts.builder()
                .subject(utente.getEmail())
                .id(UUID.randomUUID().toString())
                .claim("ruolo", utente.getRuolo().name())
                .issuedAt(Date.from(adesso))
                .expiration(Date.from(adesso.plusSeconds(durataSecondi)))
                .signWith(signingKey)
                .compact();
    }

    public String leggiEmail(String token) {
        return leggiClaims(token).getSubject();
    }

    public void revocaToken(String token) {
        var claims = leggiClaims(token);
        String jti = claims.getId();
        Date scadenza = claims.getExpiration();
        if (jti == null || scadenza == null) {
            throw new IllegalArgumentException("Il token non contiene identificativo o scadenza.");
        }
        if (!tokenRevocationRepository.isRevocato(jti)) {
            tokenRevocationRepository.salvaRevoca(new TokenRevoca(jti, scadenza));
        }
    }

    public boolean verificaAccessoAttivo(String token) {
        String jti = leggiClaims(token).getId();
        return jti != null && !tokenRevocationRepository.isRevocato(jti);
    }

    private io.jsonwebtoken.Claims leggiClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long getDurataSecondi() {
        return durataSecondi;
    }
}
