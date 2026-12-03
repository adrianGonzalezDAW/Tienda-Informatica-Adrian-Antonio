package com.opt_daw.tienda_informatica.dto;

public class CantidadLineaDto {
    private Integer cantidad;

    public CantidadLineaDto() {
    }

    public CantidadLineaDto(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}
