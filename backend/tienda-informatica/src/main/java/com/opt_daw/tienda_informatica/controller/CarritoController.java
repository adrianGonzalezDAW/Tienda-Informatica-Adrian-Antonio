package com.opt_daw.tienda_informatica.controller;

import com.opt_daw.tienda_informatica.dto.CantidadLineaDto;
import com.opt_daw.tienda_informatica.dto.CarritoDto;
import com.opt_daw.tienda_informatica.dto.LineaCarritoCrearDto;
import com.opt_daw.tienda_informatica.service.CarritoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @GetMapping("/carrito")
    public ResponseEntity<CarritoDto> verCarrito() {
        return ResponseEntity.ok(carritoService.verCarrito());
    }

    @PostMapping("/carrito/lineas")
    public ResponseEntity<CarritoDto> agregarLinea(@RequestBody LineaCarritoCrearDto dto) {
        return ResponseEntity.ok(carritoService.agregarLinea(dto));
    }

    @PutMapping("/carrito/lineas/{productoId}")
    public ResponseEntity<CarritoDto> cambiarCantidad(
            @PathVariable Long productoId,
            @RequestBody CantidadLineaDto dto) {

        return ResponseEntity.ok(carritoService.cambiarCantidad(productoId, dto));
    }

    @DeleteMapping("/carrito/lineas/{productoId}")
    public ResponseEntity<CarritoDto> quitarLinea(@PathVariable Long productoId) {
        return ResponseEntity.ok(carritoService.quitarLinea(productoId));
    }

    @DeleteMapping("/carrito")
    public ResponseEntity<Void> vaciarCarrito() {
        carritoService.vaciarCarrito();
        return ResponseEntity.noContent().build();
    }
}