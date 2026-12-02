package com.opt_daw.tienda_informatica.service;

import com.opt_daw.tienda_informatica.dto.*;
import com.opt_daw.tienda_informatica.exception.*;
import com.opt_daw.tienda_informatica.model.Carrito;
import com.opt_daw.tienda_informatica.model.LineaCarrito;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CarritoService {

    // Carritos en memoria, la clave es el id del usuario
    private final Map<Long, Carrito> carritos = new HashMap<>();

    private final ComponenteService componenteService;
    private final UsuarioActualService usuarioActualService;

    // Valores que se leen de application.properties
    private final BigDecimal costeEnvio;
    private final BigDecimal envioGratisDesde;
    private final int maxUnidadesPorProducto;

    public CarritoService(ComponenteService componenteService,
                          UsuarioActualService usuarioActualService,
                          @Value("${tienda.envio.coste}") BigDecimal costeEnvio,
                          @Value("${tienda.envio.gratis-desde}") BigDecimal envioGratisDesde,
                          @Value("${tienda.carrito.max-unidades-por-producto}") int maxUnidadesPorProducto) {
        this.componenteService = componenteService;
        this.usuarioActualService = usuarioActualService;
        this.costeEnvio = costeEnvio;
        this.envioGratisDesde = envioGratisDesde;
        this.maxUnidadesPorProducto = maxUnidadesPorProducto;
    }

    // Ver el carrito del usuario autenticado
    public synchronized CarritoDto verCarrito() {
        return convertirDto(obtenerCarrito());
    }

    // Añadir un producto al carrito, si ya estaba se suma la cantidad
    public synchronized CarritoDto agregarLinea(LineaCarritoCrearDto dto) {
        if (dto == null || dto.getProductoId() == null) {
            throw new DatosInvalidosException("Debes indicar el producto.");
        }
        if (dto.getCantidad() == null || dto.getCantidad() < 1) {
            throw new DatosInvalidosException("La cantidad mínima es 1.");
        }

        // Miramos el limite antes de sumar para que no se desborde el int
        comprobarLimite(dto.getCantidad());

        ComponenteDetalleDto producto = componenteService.buscarPorIdIncluidoRetirado(dto.getProductoId());
        Carrito carrito = obtenerCarrito();
        LineaCarrito linea = buscarLinea(carrito, dto.getProductoId());

        // Si el producto ya estaba en el carrito sumamos lo que había
        int nuevaCantidad = dto.getCantidad();
        if (linea != null) {
            nuevaCantidad = nuevaCantidad + linea.getCantidad();
        }

        validarCantidad(producto, nuevaCantidad);

        if (linea == null) {
            carrito.getLineas().add(new LineaCarrito(dto.getProductoId(), nuevaCantidad));
        } else {
            linea.setCantidad(nuevaCantidad);
        }

        return convertirDto(carrito);
    }

    // Cambiar la cantidad de una linea
    public synchronized CarritoDto cambiarCantidad(Long productoId, CantidadLineaDto dto) {
        if (dto == null || dto.getCantidad() == null || dto.getCantidad() < 1) {
            throw new DatosInvalidosException("La cantidad mínima es 1.");
        }

        Carrito carrito = obtenerCarrito();
        LineaCarrito linea = buscarLinea(carrito, productoId);

        // Si el producto no esta en el carrito lanzamos la excepcion
        if (linea == null) {
            throw new LineaCarritoNoEncontradaException("Ese producto no está en tu carrito.");
        }

        validarCantidad(componenteService.buscarPorIdIncluidoRetirado(productoId), dto.getCantidad());
        linea.setCantidad(dto.getCantidad());

        return convertirDto(carrito);
    }

    // Quitar una linea del carrito
    public synchronized CarritoDto quitarLinea(Long productoId) {
        Carrito carrito = obtenerCarrito();
        LineaCarrito linea = buscarLinea(carrito, productoId);

        if (linea == null) {
            throw new LineaCarritoNoEncontradaException("Ese producto no está en tu carrito.");
        }

        carrito.getLineas().remove(linea);

        return convertirDto(carrito);
    }

    // Vaciar el carrito, tambien lo usara PedidoService al confirmar el pedido
    public synchronized void vaciarCarrito() {
        obtenerCarrito().getLineas().clear();
    }






    // Cogemos el carrito del usuario, si no tiene lo creamos
    private Carrito obtenerCarrito() {
        Long usuarioId = usuarioActualService.obtenerUsuarioActual().getId();

        Carrito carrito = carritos.get(usuarioId);
        if (carrito == null) {
            carrito = new Carrito(usuarioId);
            carritos.put(usuarioId, carrito);
        }

        return carrito;
    }

    // Buscar una linea por el id del producto, si no esta devuelve null
    private LineaCarrito buscarLinea(Carrito carrito, Long productoId) {
        for (LineaCarrito linea : carrito.getLineas()) {
            if (linea.getProductoId().equals(productoId)) {
                return linea;
            }
        }

        return null;
    }

    // Comprobar que el producto se puede comprar en esa cantidad
    private void validarCantidad(ComponenteDetalleDto producto, int cantidad) {
        if (!producto.getActivo()) {
            throw new ProductoRetiradoException(
                    producto.getNombre() + " ya no está disponible.");
        }

        if (cantidad > producto.getStock()) {
            throw new StockInsuficienteException(
                    "Solo quedan " + producto.getStock() + " unidades de " + producto.getNombre() + ".");
        }

        comprobarLimite(cantidad);
    }

    // Maximo de unidades de un mismo producto, viene de application.properties
    private void comprobarLimite(int cantidad) {
        if (cantidad > maxUnidadesPorProducto) {
            throw new LimiteUnidadesException(
                    "No puedes comprar más de " + maxUnidadesPorProducto + " unidades de un mismo producto.");
        }
    }

    // Convertir el carrito a DTO calculando los importes y los avisos
    private CarritoDto convertirDto(Carrito carrito) {
        List<LineaCarritoDto> lineas = new ArrayList<>();
        List<String> avisos = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        int articulos = 0;

        for (LineaCarrito linea : carrito.getLineas()) {
            ComponenteDetalleDto p = componenteService.buscarPorIdIncluidoRetirado(linea.getProductoId());
            BigDecimal subtotalLinea = p.getPrecio().multiply(BigDecimal.valueOf(linea.getCantidad()));

            lineas.add(new LineaCarritoDto(p.getId(), p.getSku(), p.getNombre(), p.getImagenUrl(),
                    p.getPrecio(), linea.getCantidad(), subtotalLinea));

            subtotal = subtotal.add(subtotalLinea);
            articulos += linea.getCantidad();

            // Avisos si el producto se ha retirado o no hay stock suficiente
            if (!p.getActivo()) {
                avisos.add(p.getNombre() + ": producto retirado del catálogo.");
            } else if (p.getStock() == 0) {
                avisos.add(p.getNombre() + ": agotado.");
            } else if (p.getStock() < linea.getCantidad()) {
                avisos.add(p.getNombre() + ": solo quedan " + p.getStock() + " unidades.");
            }
        }

        // Si el subtotal no llega al minimo se cobra el envio, con el carrito vacio no se cobra
        BigDecimal gastosEnvio = BigDecimal.ZERO;
        BigDecimal faltaParaGratis = BigDecimal.ZERO;

        if (articulos > 0 && subtotal.compareTo(envioGratisDesde) < 0) {
            gastosEnvio = costeEnvio;
            faltaParaGratis = envioGratisDesde.subtract(subtotal);
        }

        BigDecimal total = subtotal.add(gastosEnvio);

        return new CarritoDto(lineas, articulos,
                redondear(subtotal), redondear(gastosEnvio), redondear(total),
                redondear(faltaParaGratis), avisos);
    }

    // Los importes siempre con 2 decimales
    private BigDecimal redondear(BigDecimal importe) {
        return importe.setScale(2, RoundingMode.HALF_UP);
    }
}