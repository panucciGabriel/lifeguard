package com.gabrielpanucci.lifeguard.controller;

import com.gabrielpanucci.lifeguard.dto.LoginRequest;
import com.gabrielpanucci.lifeguard.dto.PessoaResponse;
import com.gabrielpanucci.lifeguard.model.Pessoa;
import com.gabrielpanucci.lifeguard.service.PessoaService;
import com.gabrielpanucci.lifeguard.service.TokenService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/api/login")
public class LoginController {

    private final PessoaService pessoaService;
    private final TokenService tokenService;

    public LoginController(PessoaService pessoaService, TokenService tokenService) { this.pessoaService = pessoaService;
        this.tokenService = tokenService;
    }

    @PostMapping
    public PessoaResponse entrar(@RequestBody LoginRequest pedido, HttpServletResponse resposta) {
        Pessoa pessoa =  pessoaService.entrar(pedido.email(), pedido.senha());
        String token = tokenService.gerar(pessoa);
        ResponseCookie cookie = ResponseCookie.from("token", token).httpOnly(true).path("/").secure(true).sameSite("Lax").maxAge(Duration.ofHours(24)).build();
        resposta.addHeader("Set-Cookie", cookie.toString());
        return new PessoaResponse(pessoa.getId(), pessoa.getNome(), pessoa.getEmail());

    }
}
