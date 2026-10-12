package com.gabrielpanucci.lifeguard.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> emailJaCadastrado(EmailJaCadastradoException erro) {
        return Map.of("erro", erro.getMessage());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> emailRepetidoNoBanco (DataIntegrityViolationException erro) {
        return Map.of("erro", "E-mail já cadastrado");
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Map<String, String> credenciaisInvalidas (CredenciaisInvalidasException erro) {
        return Map.of("erro", erro.getMessage());
    }
}