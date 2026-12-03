package com.opt_daw.tienda_informatica.model;

import java.util.ArrayList;
import java.util.List;

public class Carrito {
    private Long usuarioId;
    private List<LineaCarrito> lineas = new ArrayList<>();

    public Carrito() {
    }

    public Carrito(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public List<LineaCarrito> getLineas() {
        return lineas;
    }

    public void setLineas(List<LineaCarrito> lineas) {
        this.lineas = lineas;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }
}
