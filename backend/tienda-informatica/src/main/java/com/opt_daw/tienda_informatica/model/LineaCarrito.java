package com.opt_daw.tienda_informatica.model;

public class LineaCarrito {
    private Long productoId;
    private Integer cantidad;

    public LineaCarrito() {
    }

    public LineaCarrito(Long productoId, Integer cantidad) {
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
