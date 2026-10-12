package com.gabrielpanucci.lifeguard.controller;

import com.gabrielpanucci.lifeguard.dto.LoginRequest;
import com.gabrielpanucci.lifeguard.dto.PessoaResponse;
import com.gabrielpanucci.lifeguard.model.Pessoa;
import com.gabrielpanucci.lifeguard.service.PessoaService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/login")
public class LoginController {

    private final PessoaService pessoaService;

    public LoginController(PessoaService pessoaService) { this.pessoaService = pessoaService; }

    @PostMapping
    public PessoaResponse entrar(@RequestBody LoginRequest pedido) {
        Pessoa pessoa =  pessoaService.entrar(pedido.email(),  pedido.senha());
        return new PessoaResponse(pessoa.getId(), pessoa.getNome(),pessoa.getEmail());
    }
}
