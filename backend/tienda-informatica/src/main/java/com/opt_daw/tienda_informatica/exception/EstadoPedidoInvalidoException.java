package com.opt_daw.tienda_informatica.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class EstadoPedidoInvalidoException extends ResponseStatusException {

    public EstadoPedidoInvalidoException(String mensaje) {
        super(HttpStatus.CONFLICT, mensaje);
    }
}