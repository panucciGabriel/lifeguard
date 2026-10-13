package com.gabrielpanucci.lifeguard.service;

import com.gabrielpanucci.lifeguard.exception.CredenciaisInvalidasException;
import com.gabrielpanucci.lifeguard.exception.EmailJaCadastradoException;
import com.gabrielpanucci.lifeguard.model.Pessoa;
import com.gabrielpanucci.lifeguard.repository.PessoaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PessoaService {

    private final PessoaRepository pessoaRepository;
    private final PasswordEncoder passwordEncoder;

    public PessoaService(PessoaRepository pessoaRepository, PasswordEncoder passwordEncoder) {
        this.pessoaRepository = pessoaRepository;
        this.passwordEncoder = passwordEncoder;

    }

    public Pessoa cadastrar(String nome, String email, String senha) {
        if (pessoaRepository.existsByEmail(email)) {
            throw new EmailJaCadastradoException();
        }
        String senhaHash = passwordEncoder.encode(senha);
        Pessoa pessoa = new Pessoa(nome, email, senhaHash);
        return pessoaRepository.save(pessoa);

    }

    public Pessoa entrar(String email, String senha) {
        Pessoa pessoa = pessoaRepository.findByEmail(email)
                .orElseThrow(() -> new CredenciaisInvalidasException());

        if (!passwordEncoder.matches(senha, pessoa.getSenhaHash())) {
            throw new CredenciaisInvalidasException();
        }
        return pessoa;
    }

    public Pessoa buscarPorId(Long id) {
        return pessoaRepository.findById(id)
                .orElseThrow(() -> new CredenciaisInvalidasException());
    }
}
