package com.gabrielpanucci.lifeguard.controller;

import com.gabrielpanucci.lifeguard.dto.CadastroRequest;
import com.gabrielpanucci.lifeguard.dto.PessoaResponse;
import com.gabrielpanucci.lifeguard.model.Pessoa;
import com.gabrielpanucci.lifeguard.service.PessoaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pessoas")
public class PessoaController {

    private final PessoaService pessoaService;

    public PessoaController(PessoaService pessoaService) {
        this.pessoaService = pessoaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PessoaResponse cadastrar(@RequestBody CadastroRequest pedido) {
        Pessoa pessoa = pessoaService.cadastrar(pedido.nome(), pedido.email(), pedido.senha());
        return new PessoaResponse(pessoa.getId(), pessoa.getNome(), pessoa.getEmail());
    }
}
