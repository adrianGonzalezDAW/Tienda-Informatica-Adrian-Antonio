package com.opt_daw.tienda_informatica.dto;

import com.opt_daw.tienda_informatica.enums.Rol;

public class UsuarioRolDto {

    private Rol rol;

    public UsuarioRolDto() {
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }
}