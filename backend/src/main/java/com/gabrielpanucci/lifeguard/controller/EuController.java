package com.gabrielpanucci.lifeguard.controller;

import com.gabrielpanucci.lifeguard.dto.PessoaResponse;
import com.gabrielpanucci.lifeguard.model.Pessoa;
import com.gabrielpanucci.lifeguard.service.PessoaService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/eu")
public class EuController {

    private final PessoaService pessoaService;

    public EuController(PessoaService pessoaService) {
        this.pessoaService = pessoaService;
    }

    @GetMapping
    public PessoaResponse eu(@AuthenticationPrincipal Jwt token) {
        Long id = Long.valueOf(token.getSubject());
        Pessoa pessoa = pessoaService.buscarPorId(id);
        return new PessoaResponse(pessoa.getId(), pessoa.getNome(), pessoa.getEmail());
    }
}
