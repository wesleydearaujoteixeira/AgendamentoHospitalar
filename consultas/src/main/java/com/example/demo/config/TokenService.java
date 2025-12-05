package com.example.demo.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class TokenService {

    private final SecretKey secretKey = Keys.hmacShaKeyFor("MINHA_CHAVE_SECRETA_QUE_DEVE_TER_32+CARACTERES".getBytes());

    public String gerarToken(Long idUsuario) {
        return Jwts.builder()
                .setSubject(String.valueOf(idUsuario))
                .setExpiration(new Date(System.currentTimeMillis() + 86400000)) // 1 dia
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public Long validarToken(String token) {
        String subject = Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();

        return Long.parseLong(subject);
    }
}
