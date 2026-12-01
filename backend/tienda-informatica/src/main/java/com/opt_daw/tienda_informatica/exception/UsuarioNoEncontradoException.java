package com.opt_daw.tienda_informatica.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class UsuarioNoEncontradoException extends ResponseStatusException {
    public UsuarioNoEncontradoException(String mensaje) {

             super(HttpStatus.NOT_FOUND, mensaje);
    }
}
