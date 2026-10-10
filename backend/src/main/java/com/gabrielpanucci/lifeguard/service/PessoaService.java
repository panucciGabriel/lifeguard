package com.gabrielpanucci.lifeguard.service;

import com.gabrielpanucci.lifeguard.model.Pessoa;
import com.gabrielpanucci.lifeguard.repository.PessoaRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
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
            throw new IllegalArgumentException("E-mail já cadastrado");
        }
        String senhaHash = passwordEncoder.encode(senha);
        Pessoa pessoa = new Pessoa(nome, email, senhaHash);
        return pessoaRepository.save(pessoa);

    }
}
