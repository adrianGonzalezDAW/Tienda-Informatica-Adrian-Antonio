package com.opt_daw.tienda_informatica.dto;

public class PedidoCrearDto {

    private String direccionEnvio;

    public PedidoCrearDto() {
    }

    public PedidoCrearDto(String direccionEnvio) {
        this.direccionEnvio = direccionEnvio;
    }

    public String getDireccionEnvio() {
        return direccionEnvio;
    }

    public void setDireccionEnvio(String direccionEnvio) {
        this.direccionEnvio = direccionEnvio;
    }
}