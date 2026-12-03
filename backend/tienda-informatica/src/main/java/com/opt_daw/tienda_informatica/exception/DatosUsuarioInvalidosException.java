package com.opt_daw.tienda_informatica.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class DatosUsuarioInvalidosException extends ResponseStatusException {
    public DatosUsuarioInvalidosException(String mensaje) {

      super(HttpStatus.BAD_REQUEST, mensaje);
    }
}
