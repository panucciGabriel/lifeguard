package com.gabrielpanucci.lifeguard.controller;

import com.gabrielpanucci.lifeguard.dto.LoginRequest;
import com.gabrielpanucci.lifeguard.dto.LoginResponse;
import com.gabrielpanucci.lifeguard.dto.PessoaResponse;
import com.gabrielpanucci.lifeguard.model.Pessoa;
import com.gabrielpanucci.lifeguard.service.PessoaService;
import com.gabrielpanucci.lifeguard.service.TokenService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/login")
public class LoginController {

    private final PessoaService pessoaService;
    private final TokenService tokenService;

    public LoginController(PessoaService pessoaService, TokenService tokenService) { this.pessoaService = pessoaService;
        this.tokenService = tokenService;
    }

    @PostMapping
    public LoginResponse entrar(@RequestBody LoginRequest pedido) {
        Pessoa pessoa =  pessoaService.entrar(pedido.email(),  pedido.senha());
        String token = tokenService.gerar(pessoa);
        return new LoginResponse(token, new PessoaResponse(pessoa.getId(), pessoa.getNome(),pessoa.getEmail()));
    }
}
