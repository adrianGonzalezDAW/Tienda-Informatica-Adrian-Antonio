package com.opt_daw.tienda_informatica.controller;

import com.opt_daw.tienda_informatica.dto.UsuarioActualizarDto;
import com.opt_daw.tienda_informatica.dto.UsuarioDto;
import com.opt_daw.tienda_informatica.dto.UsuarioRolDto;
import com.opt_daw.tienda_informatica.service.UsuarioActualService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class UsuarioController {

    private final UsuarioActualService usuarioActualService;

    public UsuarioController(UsuarioActualService usuarioActualService) {
        this.usuarioActualService = usuarioActualService;
    }

    // Obtener los datos del usuario autenticado
    @GetMapping("/usuarios/me")
    public ResponseEntity<UsuarioDto> obtenerUsuarioActual() {
        return ResponseEntity.ok(usuarioActualService.obtenerUsuarioActual());
    }

    // Modificar los datos del usuario autenticado
    @PutMapping("/usuarios/me")
    public ResponseEntity<UsuarioDto> modificarUsuarioActual(
            @RequestBody UsuarioActualizarDto dto) {

        return ResponseEntity.ok(usuarioActualService.modificarUsuarioActual(dto));
    }

    // Listar todos los usuarios
    @GetMapping("/admin/usuarios")
    public ResponseEntity<List<UsuarioDto>> listarUsuarios() {
        return ResponseEntity.ok(usuarioActualService.listarUsuarios());
    }

    // Cambiar el rol de un usuario
    @PutMapping("/admin/usuarios/{id}/rol")
    public ResponseEntity<UsuarioDto> cambiarRol(
            @PathVariable Long id,
            @RequestBody UsuarioRolDto dto) {

        return ResponseEntity.ok(usuarioActualService.cambiarRol(id, dto.getRol()));
    }
}