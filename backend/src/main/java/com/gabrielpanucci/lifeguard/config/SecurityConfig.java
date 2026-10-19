package com.gabrielpanucci.lifeguard.config;

import jakarta.servlet.http.Cookie;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.util.WebUtils;

import javax.crypto.SecretKey;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(sessao ->
                        sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(rotas -> rotas
                        .requestMatchers(HttpMethod.POST, "/api/pessoas",
                                "/api/login", "/api/logout").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/api/status").permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(servidor -> servidor.jwt(Customizer.withDefaults()));
        return http.build();
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey chaveDoToken) {
        return NimbusJwtDecoder.withSecretKey(chaveDoToken).build();
    }

    @Bean
    public BearerTokenResolver lerTokenDoCookie() {
        return pedido -> {
            String caminho = pedido.getRequestURI();
            if (caminho.equals("/api/login") || caminho.equals("/api/pessoas") || caminho.equals("/api/status") || caminho.equals("/api/logout")) {
                return null;
            }
            Cookie cookiePedido = WebUtils.getCookie(pedido, "token");
            if (cookiePedido == null) {
                return null;
            } else {
                return cookiePedido.getValue();
            }
        };
    }
}
