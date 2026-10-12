package com.gabrielpanucci.lifeguard.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
public class TokenConfig {

    // Segredo que assina os tokens (variável JWT_SECRET, pelo menos 32 caracteres; nunca no repositório)
    @Value("${app.jwt-secret}")
    private String segredo;

    // Uma única chave para o app inteiro: o login assina o token com ela, o Security (degrau 3) confere
    @Bean
    public SecretKey chaveDoToken() {
        return new SecretKeySpec(segredo.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey chaveDoToken) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(chaveDoToken));
    }
}
