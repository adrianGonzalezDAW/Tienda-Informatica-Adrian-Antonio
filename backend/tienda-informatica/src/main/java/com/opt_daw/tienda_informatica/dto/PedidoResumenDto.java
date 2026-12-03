package com.opt_daw.tienda_informatica.dto;

import com.opt_daw.tienda_informatica.enums.EstadoPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PedidoResumenDto {

    private Long id;
    private String codigo;
    private String email;
    private EstadoPedido estado;
    private BigDecimal total;
    private LocalDateTime fechaCreacion;

    public PedidoResumenDto() {
    }

    public PedidoResumenDto(Long id, String email,
                            EstadoPedido estado, BigDecimal total,
                            LocalDateTime fechaCreacion) {
        this.id = id;
        this.email = email;
        this.estado = estado;
        this.total = total;
        this.fechaCreacion = fechaCreacion;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }
}