package com.opt_daw.tienda_informatica.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class CarritoVacioException extends ResponseStatusException {

    public CarritoVacioException(String mensaje) {
        super(HttpStatus.CONFLICT, mensaje);
    }
}