package com.opt_daw.tienda_informatica.service;

import com.google.firebase.auth.FirebaseToken;
import com.opt_daw.tienda_informatica.dto.UsuarioActualizarDto;
import com.opt_daw.tienda_informatica.dto.UsuarioDto;
import com.opt_daw.tienda_informatica.enums.Rol;
import com.opt_daw.tienda_informatica.exception.DatosUsuarioInvalidosException;
import com.opt_daw.tienda_informatica.exception.UsuarioNoEncontradoException;
import com.opt_daw.tienda_informatica.model.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class UsuarioActualService {

    private final List<Usuario> usuarios = new ArrayList<>();
    private Long id = 0L;

    private final HttpServletRequest request;

    @Value("${tienda.admins:}")
    private String administradores;

    public UsuarioActualService(HttpServletRequest request) {
        this.request = request;
    }

    // Obtener el usuario autenticado
    public synchronized UsuarioDto obtenerUsuarioActual() {

        FirebaseToken token = obtenerTokenFirebase();

        String uid = token.getUid();
        String email = token.getEmail();

        for (Usuario u : usuarios) {
            if (uid.equals(u.getUid())) {
                return convertirDto(u);
            }
        }

        if (email == null || email.isBlank()) {
            throw new DatosUsuarioInvalidosException(
                    "El email es obligatorio.");
        }

        // Crear el usuario si accede por primera vez
        Usuario usuario = new Usuario();

        usuario.setId(++id);
        usuario.setUid(uid);
        usuario.setEmail(email);
        usuario.setNombre("");
        usuario.setDireccionEnvio("");
        usuario.setFechaAlta(LocalDateTime.now());

        if (token.isEmailVerified() && esAdministrador(email)) {
            usuario.setRol(Rol.ADMIN);
        } else {
            usuario.setRol(Rol.CLIENTE);
        }

        usuarios.add(usuario);

        return convertirDto(usuario);
    }

    // Modificar el usuario autenticado
    public synchronized UsuarioDto modificarUsuarioActual(UsuarioActualizarDto dto) {

        FirebaseToken token = obtenerTokenFirebase();

        if (dto == null) {
            throw new DatosUsuarioInvalidosException(
                    "Los datos del usuario son obligatorios.");
        }

        if (dto.getNombre() == null || dto.getNombre().isBlank()) {
            throw new DatosUsuarioInvalidosException(
                    "El nombre es obligatorio.");
        }

        obtenerUsuarioActual();

        for (Usuario u : usuarios) {
            if (token.getUid().equals(u.getUid())) {

                u.setNombre(dto.getNombre().trim());
                u.setDireccionEnvio(dto.getDireccionEnvio());

                return convertirDto(u);
            }
        }

        throw new UsuarioNoEncontradoException(
                "No se ha encontrado el usuario.");
    }

    // Listar todos los usuarios
    public synchronized List<UsuarioDto> listarUsuarios() {

        comprobarAdministrador();

        List<UsuarioDto> lista = new ArrayList<>();

        for (Usuario u : usuarios) {
            lista.add(convertirDto(u));
        }

        return lista;
    }

    // Cambiar el rol de un usuario
    public synchronized UsuarioDto cambiarRol(Long id, Rol rol) {

        comprobarAdministrador();

        if (rol == null) {
            throw new DatosUsuarioInvalidosException(
                    "El rol es obligatorio.");
        }

        for (Usuario u : usuarios) {
            if (u.getId().equals(id)) {

                u.setRol(rol);

                return convertirDto(u);
            }
        }

        throw new UsuarioNoEncontradoException(
                "No se ha encontrado el usuario.");
    }

    // Comprobar si el email está en application.properties
    private boolean esAdministrador(String email) {

        String[] listaAdministradores = administradores.split(",");

        for (String administrador : listaAdministradores) {
            if (email.equalsIgnoreCase(administrador.trim())) {
                return true;
            }
        }

        return false;
    }

    // Obtener el token verificado por Firebase
    private FirebaseToken obtenerTokenFirebase() {

        Object token = request.getAttribute("firebaseToken");

        if (!(token instanceof FirebaseToken)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "El usuario no está autenticado.");
        }

        return (FirebaseToken) token;
    }

    // Comprobar si el usuario actual es administrador
    private void comprobarAdministrador() {

        UsuarioDto usuario = obtenerUsuarioActual();

        if (usuario.getRol() != Rol.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No tienes permisos de administrador.");
        }
    }

    // Convertir Usuario a UsuarioDto
    private UsuarioDto convertirDto(Usuario u) {

        return new UsuarioDto(
                u.getId(),
                u.getEmail(),
                u.getNombre(),
                u.getDireccionEnvio(),
                u.getRol(),
                u.getFechaAlta()
        );
    }
}
