package com.opt_daw.tienda_informatica.dto;

import com.opt_daw.tienda_informatica.enums.EstadoPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PedidoDetalleDto {

    private Long id;
    private Long usuarioId;
    private String codigo;
    private String email;
    private List<LineaPedidoDto> lineas;
    private EstadoPedido estado;
    private BigDecimal subtotal;
    private BigDecimal gastosEnvio;
    private BigDecimal total;
    private String direccionEnvio;
    private LocalDateTime fechaCreacion;

    public PedidoDetalleDto() {
    }

    public PedidoDetalleDto(Long id, Long usuarioId, String email,
                            List<LineaPedidoDto> lineas,
                            EstadoPedido estado, BigDecimal subtotal,
                            BigDecimal gastosEnvio, BigDecimal total,
                            String direccionEnvio,
                            LocalDateTime fechaCreacion) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.email = email;
        this.lineas = lineas;
        this.estado = estado;
        this.subtotal = subtotal;
        this.gastosEnvio = gastosEnvio;
        this.total = total;
        this.direccionEnvio = direccionEnvio;
        this.fechaCreacion = fechaCreacion;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<LineaPedidoDto> getLineas() {
        return lineas;
    }

    public void setLineas(List<LineaPedidoDto> lineas) {
        this.lineas = lineas;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getGastosEnvio() {
        return gastosEnvio;
    }

    public void setGastosEnvio(BigDecimal gastosEnvio) {
        this.gastosEnvio = gastosEnvio;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getDireccionEnvio() {
        return direccionEnvio;
    }

    public void setDireccionEnvio(String direccionEnvio) {
        this.direccionEnvio = direccionEnvio;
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