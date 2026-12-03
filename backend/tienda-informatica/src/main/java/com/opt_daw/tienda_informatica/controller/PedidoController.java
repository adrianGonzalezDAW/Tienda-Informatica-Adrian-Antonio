package com.opt_daw.tienda_informatica.controller;

import com.opt_daw.tienda_informatica.dto.*;
import com.opt_daw.tienda_informatica.enums.EstadoPedido;
import com.opt_daw.tienda_informatica.service.PedidoService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // Confirmar el carrito

    @PostMapping("/pedidos")
    public ResponseEntity<PedidoDetalleDto> confirmarPedido(
            @RequestBody(required = false) PedidoCrearDto dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pedidoService.confirmarPedido(dto));
    }

    // Listar mis pedidos

    @GetMapping("/pedidos")
    public ResponseEntity<List<PedidoResumenDto>> listarMisPedidos(
            @RequestParam(required = false) EstadoPedido estado) {

        return ResponseEntity.ok(
                pedidoService.listarMisPedidos(estado));
    }

    // Consultar uno de mis pedidos

    @GetMapping("/pedidos/{id}")
    public ResponseEntity<PedidoDetalleDto> buscarMiPedido(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                pedidoService.buscarMiPedido(id));
    }

    // Cancelar uno de mis pedidos

    @PutMapping("/pedidos/{id}/cancelar")
    public ResponseEntity<PedidoDetalleDto> cancelarMiPedido(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                pedidoService.cancelarMiPedido(id));
    }

    // Listar todos los pedidos con filtros

    @GetMapping("/admin/pedidos")
    public ResponseEntity<List<PedidoResumenDto>> listarTodos(
            @RequestParam(required = false) EstadoPedido estado,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate desde,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate hasta,

            @RequestParam(required = false) String email) {

        return ResponseEntity.ok(
                pedidoService.listarTodos(estado, desde, hasta, email));
    }

    // Consultar cualquier pedido como administrador

    @GetMapping("/admin/pedidos/{id}")
    public ResponseEntity<PedidoDetalleDto> buscarPedidoAdmin(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                pedidoService.buscarPedidoAdmin(id));
    }

    // Cambiar el estado de un pedido

    @PutMapping("/admin/pedidos/{id}/estado")
    public ResponseEntity<PedidoDetalleDto> cambiarEstado(
            @PathVariable Long id,
            @RequestBody PedidoEstadoDto dto) {

        return ResponseEntity.ok(
                pedidoService.cambiarEstado(id, dto));
    }
}