package com.gabrielpanucci.lifeguard.repository;

import com.gabrielpanucci.lifeguard.model.Pessoa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PessoaRepository extends JpaRepository<Pessoa, Long> {

    Optional<Pessoa> findByEmail(String email);

    boolean existsByEmail(String email);
}
