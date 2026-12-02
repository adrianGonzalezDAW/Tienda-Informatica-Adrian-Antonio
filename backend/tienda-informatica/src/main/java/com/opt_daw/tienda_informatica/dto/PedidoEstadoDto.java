package com.opt_daw.tienda_informatica.dto;

import com.opt_daw.tienda_informatica.enums.EstadoPedido;

public class PedidoEstadoDto {

    private EstadoPedido estado;

    public PedidoEstadoDto() {
    }

    public PedidoEstadoDto(EstadoPedido estado) {
        this.estado = estado;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }
}