package com.opt_daw.tienda_informatica.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class StockInsuficienteException extends ResponseStatusException {
    public StockInsuficienteException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
