package com.opt_daw.tienda_informatica.dto;

public class LineaCarritoCrearDto {
    private Long productoId;
    private Integer cantidad;

    public LineaCarritoCrearDto() {
    }

    public LineaCarritoCrearDto(Long productoId, Integer cantidad) {
        this.productoId = productoId;
        this.cantidad = cantidad;
    }

    public Long getProductoId() {
        return productoId;
    }

    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}
