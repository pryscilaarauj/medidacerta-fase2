package com.medidacerta.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtService {

    private final SecretKey chave;
    private final long expiracaoMinutos;

    public JwtService(@Value("${app.jwt.secret}") String segredo,
                      @Value("${app.jwt.expiration-minutes:120}") long expiracaoMinutos) {
        this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        this.expiracaoMinutos = expiracaoMinutos;
    }

    public String gerar(UUID usuarioId, String nome) {
        Date agora = new Date();
        return Jwts.builder()
                .subject(usuarioId.toString())
                .claim("nome", nome)
                .issuedAt(agora)
                .expiration(new Date(agora.getTime() + expiracaoMinutos * 60_000L))
                .signWith(chave)
                .compact();
    }

    public Optional<UUID> validar(String token) {
        try {
            String sub = Jwts.parser().verifyWith(chave).build()
                    .parseSignedClaims(token).getPayload().getSubject();
            return Optional.of(UUID.fromString(sub));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
