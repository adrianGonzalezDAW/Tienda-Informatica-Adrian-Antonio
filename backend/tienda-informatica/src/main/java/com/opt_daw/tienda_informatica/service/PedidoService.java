package com.opt_daw.tienda_informatica.service;

import com.opt_daw.tienda_informatica.dto.*;
import com.opt_daw.tienda_informatica.enums.EstadoPedido;
import com.opt_daw.tienda_informatica.enums.Rol;
import com.opt_daw.tienda_informatica.exception.*;
import com.opt_daw.tienda_informatica.model.LineaPedido;
import com.opt_daw.tienda_informatica.model.Pedido;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class PedidoService {

    private final List<Pedido> pedidos = new ArrayList<>();

    private Long id = 0L;
    private Long idLinea = 0L;

    private final CarritoService carritoService;
    private final ComponenteService componenteService;
    private final UsuarioActualService usuarioActualService;

    public PedidoService(CarritoService carritoService,
                         ComponenteService componenteService,
                         UsuarioActualService usuarioActualService) {

        this.carritoService = carritoService;
        this.componenteService = componenteService;
        this.usuarioActualService = usuarioActualService;
    }

    // CONFIRMAR PEDIDO

    public synchronized PedidoDetalleDto confirmarPedido(PedidoCrearDto dto) {

        UsuarioDto usuario = usuarioActualService.obtenerUsuarioActual();

        String direccion = null;

        if (dto != null) {
            direccion = dto.getDireccionEnvio();
        }

        // Si no se indica direccion, usamos la del perfil
        if (direccion == null || direccion.isBlank()) {
            direccion = usuario.getDireccionEnvio();
        }

        if (direccion == null || direccion.isBlank()) {
            throw new DatosInvalidosException(
                    "Debes indicar una dirección de envío.");
        }

        // Evitamos modificaciones del carrito durante la compra
        synchronized (carritoService) {

            // Evitamos modificaciones del stock durante la compra
            synchronized (componenteService) {

                CarritoDto carrito = carritoService.verCarrito();

                if (carrito.getLineas().isEmpty()) {
                    throw new CarritoVacioException(
                            "No puedes confirmar un carrito vacío.");
                }

                // Comprobamos todas las lineas antes de modificar el stock
                List<String> errores = new ArrayList<>();

                for (LineaCarritoDto linea : carrito.getLineas()) {

                    ComponenteDetalleDto componente =
                            componenteService.buscarPorIdIncluidoRetirado(
                                    linea.getProductoId());

                    if (!componente.getActivo()) {

                        errores.add(componente.getNombre()
                                + ": producto retirado.");

                    } else if (componente.getStock() < linea.getCantidad()) {

                        errores.add(componente.getNombre()
                                + ": solo quedan "
                                + componente.getStock()
                                + " unidades.");
                    }
                }

                if (!errores.isEmpty()) {
                    throw new StockInsuficienteException(
                            String.join("; ", errores));
                }

                // Creamos las lineas del pedido
                List<LineaPedido> lineas = new ArrayList<>();

                for (LineaCarritoDto linea : carrito.getLineas()) {

                    LineaPedido lineaPedido = new LineaPedido(
                            ++idLinea,
                            linea.getProductoId(),
                            linea.getNombre(),
                            linea.getCantidad(),
                            linea.getPrecioUnitario(),
                            linea.getSubtotal()
                    );

                    lineas.add(lineaPedido);
                }

                // Creamos el pedido con estado PENDIENTE
                Pedido pedido = new Pedido(
                        ++id,
                        usuario.getId(),
                        usuario.getEmail(),
                        lineas,
                        EstadoPedido.PENDIENTE,
                        carrito.getSubtotal(),
                        carrito.getGastosEnvio(),
                        carrito.getTotal(),
                        direccion.trim(),
                        LocalDateTime.now()
                );

                // Descontamos el stock
                for (LineaPedido linea : lineas) {

                    StockDto stockDto = new StockDto();

                    stockDto.setCantidad(-linea.getCantidad());

                    componenteService.actualizarStock(
                            linea.getProductoId(), stockDto);
                }

                pedidos.add(pedido);

                // Vaciamos el carrito una vez confirmado
                carritoService.vaciarCarrito();

                return convertirDetalle(pedido);
            }
        }
    }

    // PEDIDOS DEL CLIENTE

    public synchronized List<PedidoResumenDto> listarMisPedidos(
            EstadoPedido estado) {

        UsuarioDto usuario = usuarioActualService.obtenerUsuarioActual();

        List<PedidoResumenDto> lista = new ArrayList<>();

        for (Pedido pedido : pedidos) {

            if (!pedido.getUsuarioId().equals(usuario.getId())) {
                continue;
            }

            if (estado != null && pedido.getEstado() != estado) {
                continue;
            }

            lista.add(convertirResumen(pedido));
        }

        return lista;
    }

    // Consultar uno de mis pedidos

    public synchronized PedidoDetalleDto buscarMiPedido(Long id) {

        Pedido pedido = obtenerMiPedido(id);

        return convertirDetalle(pedido);
    }

    // Cancelar uno de mis pedidos

    public synchronized PedidoDetalleDto cancelarMiPedido(Long id) {

        Pedido pedido = obtenerMiPedido(id);

        cambiarEstadoPedido(pedido, EstadoPedido.CANCELADO);

        return convertirDetalle(pedido);
    }

    // PEDIDOS DEL ADMINISTRADOR

    public synchronized List<PedidoResumenDto> listarTodos(
            EstadoPedido estado, LocalDate desde,
            LocalDate hasta, String email) {

        comprobarAdministrador();

        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new DatosInvalidosException(
                    "La fecha desde no puede ser posterior a la fecha hasta.");
        }

        List<PedidoResumenDto> lista = new ArrayList<>();

        for (Pedido pedido : pedidos) {

            // Filtro por estado
            if (estado != null && pedido.getEstado() != estado) {
                continue;
            }

            // Filtro por fecha inicial
            if (desde != null &&
                    pedido.getFechaCreacion().toLocalDate().isBefore(desde)) {
                continue;
            }

            // Filtro por fecha final
            if (hasta != null &&
                    pedido.getFechaCreacion().toLocalDate().isAfter(hasta)) {
                continue;
            }

            // Filtro por email
            if (email != null && !email.isBlank() &&
                    !pedido.getEmail().equalsIgnoreCase(email.trim())) {
                continue;
            }

            lista.add(convertirResumen(pedido));
        }

        return lista;
    }

    // Consultar cualquier pedido

    public synchronized PedidoDetalleDto buscarPedidoAdmin(Long id) {

        comprobarAdministrador();

        Pedido pedido = obtenerPedido(id);

        return convertirDetalle(pedido);
    }

    // Cambiar el estado de un pedido

    public synchronized PedidoDetalleDto cambiarEstado(
            Long id, PedidoEstadoDto dto) {

        comprobarAdministrador();

        if (dto == null || dto.getEstado() == null) {
            throw new DatosInvalidosException(
                    "Debes indicar el nuevo estado.");
        }

        Pedido pedido = obtenerPedido(id);

        cambiarEstadoPedido(pedido, dto.getEstado());

        return convertirDetalle(pedido);
    }

    // METODOS AUXILIARES

    // Buscar un pedido por su id

    private Pedido obtenerPedido(Long id) {

        for (Pedido pedido : pedidos) {

            if (pedido.getId().equals(id)) {
                return pedido;
            }
        }

        throw new PedidoNoEncontradoException(
                "Pedido no encontrado.");
    }

    // Buscar un pedido que pertenezca al usuario autenticado

    private Pedido obtenerMiPedido(Long id) {

        UsuarioDto usuario = usuarioActualService.obtenerUsuarioActual();

        Pedido pedido = obtenerPedido(id);

        if (!pedido.getUsuarioId().equals(usuario.getId())) {
            throw new PedidoNoEncontradoException(
                    "Pedido no encontrado.");
        }

        return pedido;
    }

    // Comprobar si el cambio de estado es valido

    private void cambiarEstadoPedido(Pedido pedido, EstadoPedido nuevo) {

        if (!pedido.getEstado().puedeCambiarA(nuevo)) {

            throw new EstadoPedidoInvalidoException(
                    "No se puede cambiar el pedido de "
                            + pedido.getEstado()
                            + " a " + nuevo + ".");
        }

        // Si se cancela, reponemos el stock
        if (nuevo == EstadoPedido.CANCELADO) {
            reponerStock(pedido);
        }

        pedido.setEstado(nuevo);
    }

    // Reponer el stock de todas las lineas del pedido

    private void reponerStock(Pedido pedido) {

        synchronized (componenteService) {

            // Comprobamos todas las lineas antes de reponer
            for (LineaPedido linea : pedido.getLineas()) {

                ComponenteDetalleDto componente =
                        componenteService.buscarPorIdIncluidoRetirado(
                                linea.getProductoId());

                long nuevoStock = (long) componente.getStock()
                        + linea.getCantidad();

                if (nuevoStock > Integer.MAX_VALUE) {
                    throw new DatosInvalidosException(
                            "El stock supera el máximo permitido.");
                }
            }

            for (LineaPedido linea : pedido.getLineas()) {

                StockDto stockDto = new StockDto();

                stockDto.setCantidad(linea.getCantidad());

                componenteService.actualizarStock(
                        linea.getProductoId(), stockDto);
            }
        }
    }

    // Comprobar permisos de administrador

    private void comprobarAdministrador() {

        UsuarioDto usuario = usuarioActualService.obtenerUsuarioActual();

        if (usuario.getRol() != Rol.ADMIN) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No tienes permisos de administrador.");
        }
    }

    // CONVERSIONES A DTO

    private PedidoResumenDto convertirResumen(Pedido pedido) {

        return new PedidoResumenDto(
                pedido.getId(),
                pedido.getEmail(),
                pedido.getEstado(),
                pedido.getTotal(),
                pedido.getFechaCreacion()
        );
    }

    private PedidoDetalleDto convertirDetalle(Pedido pedido) {

        List<LineaPedidoDto> lineas = new ArrayList<>();

        for (LineaPedido linea : pedido.getLineas()) {

            lineas.add(new LineaPedidoDto(
                    linea.getProductoId(),
                    linea.getNombre(),
                    linea.getCantidad(),
                    linea.getPrecioUnitario(),
                    linea.getSubtotal()
            ));
        }

        return new PedidoDetalleDto(
                pedido.getId(),
                pedido.getUsuarioId(),
                pedido.getEmail(),
                lineas,
                pedido.getEstado(),
                pedido.getSubtotal(),
                pedido.getGastosEnvio(),
                pedido.getTotal(),
                pedido.getDireccionEnvio(),
                pedido.getFechaCreacion()
        );
    }
}
