package com.medidacerta.web;

import org.springframework.http.HttpStatus;

/** Erro de regra de negócio com o status HTTP correspondente. */
public class NegocioException extends RuntimeException {

    private final HttpStatus status;

    public NegocioException(HttpStatus status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
