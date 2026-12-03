package com.opt_daw.tienda_informatica.service;

import com.opt_daw.tienda_informatica.dto.*;
import com.opt_daw.tienda_informatica.enums.DireccionOrden;
import com.opt_daw.tienda_informatica.enums.OrdenarPor;
import com.opt_daw.tienda_informatica.exception.*;
import com.opt_daw.tienda_informatica.model.Categoria;
import com.opt_daw.tienda_informatica.model.Componente;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ComponenteService {

    private final List<Componente> componentes = new ArrayList<>(List.of(
            new Componente(1L, "GPU-001", "NVIDIA RTX 4060", "Tarjeta gráfica de 8 GB GDDR6.", new BigDecimal("299.99"), 15, "https://dlcdnwebimgs.asus.com/gain/63274cba-e969-4541-84c6-3f344b059266/w692", true, true, LocalDateTime.now(), new Categoria(1L, "Tarjetas gráficas", "GPUs dedicadas para gaming y renderizado."), "NVIDIA", 36),
            new Componente(2L, "GPU-002", "AMD Radeon RX 7700 XT", "Tarjeta gráfica de 12 GB GDDR6.", new BigDecimal("429.99"), 8, "https://s13emagst.akamaized.net/products/60144/60143618/images/res_17effbb3615e76d1b6338699480a2904.jpg", true, false, LocalDateTime.now(), new Categoria(1L, "Tarjetas gráficas", "GPUs dedicadas para gaming y renderizado."), "AMD", 36),
            new Componente(3L, "GPU-003", "NVIDIA RTX 4070 Super", "Tarjeta gráfica de 12 GB GDDR6X.", new BigDecimal("599.99"), 3, "https://thumb.pccomponentes.com/w-530-530/articles/1081/10810491/1558-msi-geforce-rtx-4070-super-ventus-2x-oc-12gb-gddr6x-dlss3.jpg", true, true, LocalDateTime.now(), new Categoria(1L, "Tarjetas gráficas", "GPUs dedicadas para gaming y renderizado."), "NVIDIA", 36),
            new Componente(4L, "SSD-001", "Samsung 990 PRO 1TB", "Unidad SSD NVMe M.2 PCIe 4.0.", new BigDecimal("109.99"), 20, "https://www.jumbo-computer.com/cdn/shop/files/tw-990pro-nvme-m2-ssd-mz-v9p1t0bw-534292579_1600x.png?v=1739431940", true, true, LocalDateTime.now(), new Categoria(2L, "Almacenamiento SSD", "Unidades NVMe M.2 y SATA de 2,5 pulgadas."), "Samsung", 60),
            new Componente(5L, "SSD-002", "Kingston NV2 1TB", "Unidad SSD NVMe M.2 de 1 TB.", new BigDecimal("59.99"), 30, "https://img.ep-cdn.com/i/500/500/xw/xwrjgqmetzubodcfphik/kingston-1tb-m-2-nvme-snv2s-1000g-ssd-nv2-series-ssd-hard-disk-cene.jpg", true, false, LocalDateTime.now(), new Categoria(2L, "Almacenamiento SSD", "Unidades NVMe M.2 y SATA de 2,5 pulgadas."), "Kingston", 36),
            new Componente(6L, "SSD-003", "Crucial MX500 500GB", "Unidad SSD SATA de 2,5 pulgadas.", new BigDecimal("44.99"), 0, "https://i.ebayimg.com/images/g/xa0AAOSwDypeTwUa/s-l1200.jpg", true, false, LocalDateTime.now(), new Categoria(2L, "Almacenamiento SSD", "Unidades NVMe M.2 y SATA de 2,5 pulgadas."), "Crucial", 60),
            new Componente(7L, "PER-001", "Logitech G502 HERO", "Ratón gaming con sensor óptico.", new BigDecimal("49.99"), 25, "https://static.gamesmen.com.au/media/catalog/product/cache/43c1b9e48526c06c9c8010675100b71d/l/o/logitech_g502_hero_high_performance_gaming_mouse_1_.jpg", true, true, LocalDateTime.now(), new Categoria(3L, "Periféricos", "Ratones, teclados y auriculares."), "Logitech", 36),
            new Componente(8L, "PER-002", "Corsair K70 RGB", "Teclado mecánico con iluminación RGB.", new BigDecimal("129.99"), 10, "https://www.pbtech.co.nz/imgprod/K/E/KEYCOR9109414__1.jpg", true, false, LocalDateTime.now(), new Categoria(3L, "Periféricos", "Ratones, teclados y auriculares."), "Corsair", 36),
            new Componente(9L, "PER-003", "HyperX Cloud II", "Auriculares gaming con micrófono.", new BigDecimal("79.99"), 2, "https://phucanhcdn.com/media/product/45742_hea_hp_4p5m0aa_a.jpg", true, false, LocalDateTime.now(), new Categoria(3L, "Periféricos", "Ratones, teclados y auriculares."), "HyperX", 36)));

    private Long id = 9L;

    private final CategoriaService categoriaService;

    public ComponenteService(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    // LISTADOS

    public synchronized List<ComponenteResumenDto> listarActivos() {
        List<ComponenteResumenDto> lista = new ArrayList<>();

        for (Componente c : componentes) {
            if (c.getActivo()) {
                lista.add(convertirResumen(c));
            }
        }

        return lista;
    }

    public synchronized List<ComponenteDetalleDto> listarTodos() {
        List<ComponenteDetalleDto> lista = new ArrayList<>();

        for (Componente c : componentes) {
            lista.add(convertirDetalle(c));
        }

        return lista;
    }

    public synchronized ComponenteDetalleDto buscarPorId(Long id) {
        for (Componente c : componentes) {
            if (c.getId().equals(id) && c.getActivo()) {
                return convertirDetalle(c);
            }
        }

        throw new ComponenteNoEncontradoException("Componente no encontrado.");
    }


    public synchronized ComponenteDetalleDto buscarPorIdIncluidoRetirado(Long id) {
        for (Componente c : componentes) {
            if (c.getId().equals(id)) {
                return convertirDetalle(c);
            }
        }

        throw new ComponenteNoEncontradoException("Componente no encontrado.");
    }

    public synchronized List<ComponenteResumenDto> listarDestacados() {
        List<ComponenteResumenDto> lista = new ArrayList<>();

        for (Componente c : componentes) {
            if (c.getActivo() && c.getDestacado()) {
                lista.add(convertirResumen(c));
            }
        }

        return lista;
    }

    public synchronized ComponenteDetalleDto buscarPorSku(String sku) {
        for (Componente c : componentes) {
            if (c.getSku().equalsIgnoreCase(sku) && c.getActivo()) {
                return convertirDetalle(c);
            }
        }

        throw new ComponenteNoEncontradoException("Componente no encontrado.");
    }

    public synchronized List<ComponenteResumenDto> listarPorCategoria(Long categoriaId) {
        List<ComponenteResumenDto> lista = new ArrayList<>();

        for (Componente c : componentes) {
            if (c.getActivo() && c.getCategoria().getId().equals(categoriaId)) {
                lista.add(convertirResumen(c));
            }
        }

        return lista;
    }

    public synchronized List<ComponenteResumenDto> listarStockBajo(int umbral) {
        List<ComponenteResumenDto> lista = new ArrayList<>();

        for (Componente c : componentes) {
            if (c.getActivo() && c.getStock() <= umbral) {
                lista.add(convertirResumen(c));
            }
        }

        return lista;
    }

    // FILTROS Y ORDENACIÓN

    public synchronized List<ComponenteResumenDto> filtrar(ComponenteFiltroDto filtro) {
        List<Componente> filtrados = new ArrayList<>();

        for (Componente c : componentes) {
            if (!c.getActivo()) {
                continue;
            }

            if (filtro.getCategoriaId() != null &&
                    !c.getCategoria().getId().equals(filtro.getCategoriaId())) {
                continue;
            }

            if (filtro.getPrecioMin() != null &&
                    c.getPrecio().compareTo(filtro.getPrecioMin()) < 0) {
                continue;
            }

            if (filtro.getPrecioMax() != null &&
                    c.getPrecio().compareTo(filtro.getPrecioMax()) > 0) {
                continue;
            }

            if (Boolean.TRUE.equals(filtro.getSoloDisponibles()) && c.getStock() <= 0) {
                continue;
            }

            if (filtro.getMarca() != null &&
                    !c.getMarca().equalsIgnoreCase(filtro.getMarca())) {
                continue;
            }

            if (filtro.getBuscar() != null && !filtro.getBuscar().isBlank()) {
                String texto = normalizar(filtro.getBuscar());
                String datos = normalizar(c.getNombre() + " " + c.getSku()
                        + " " + c.getDescripcion() + " " + c.getMarca());

                if (!datos.contains(texto)) {
                    continue;
                }
            }

            filtrados.add(c);
        }

        String orden = filtro.getOrden();
        String direccion = filtro.getDireccion();

        if (orden == null) orden = "NOMBRE";
        if (direccion == null) direccion = "ASC";

        OrdenarPor tipo;
        DireccionOrden sentido;

        try {
            tipo = OrdenarPor.valueOf(orden.toUpperCase());
            sentido = DireccionOrden.valueOf(direccion.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new DatosInvalidosException("Ordenación no válida.");
        }

        // ORDENACION
        for (int i = 0; i < filtrados.size() - 1; i++) {
            for (int j = 0; j < filtrados.size() - 1 - i; j++) {
                Componente a = filtrados.get(j);
                Componente b = filtrados.get(j + 1);
                int comparacion = 0;

                if (tipo == OrdenarPor.NOMBRE) {
                    comparacion = a.getNombre().compareToIgnoreCase(b.getNombre());
                } else if (tipo == OrdenarPor.PRECIO) {
                    comparacion = a.getPrecio().compareTo(b.getPrecio());
                } else if (tipo == OrdenarPor.NOVEDAD) {
                    comparacion = a.getFechaAlta().compareTo(b.getFechaAlta());
                }

                if (sentido == DireccionOrden.DESC) {
                    comparacion = -comparacion;
                }

                if (comparacion > 0) {
                    filtrados.set(j, b);
                    filtrados.set(j + 1, a);
                }
            }
        }

        List<ComponenteResumenDto> resultado = new ArrayList<>();

        for (Componente c : filtrados) {
            resultado.add(convertirResumen(c));
        }

        return resultado;
    }

    // CREAR Y MODIFICAR

    public synchronized ComponenteDetalleDto crear(ComponenteCrearDto dto) {
        validarDatos(dto);

        String sku = dto.getSku().trim().toUpperCase();

        for (Componente c : componentes) {
            if (c.getSku().equals(sku)) {
                throw new ComponenteDuplicadoException("Ya existe un componente con ese SKU.");
            }
        }

        Categoria categoria = obtenerCategoria(dto.getCategoriaId());

        Componente c = new Componente();
        c.setId(++id);
        c.setSku(sku);
        c.setNombre(dto.getNombre());
        c.setDescripcion(dto.getDescripcion());
        c.setPrecio(dto.getPrecio());
        c.setStock(dto.getStock());
        c.setImagenUrl(dto.getImagenUrl());
        c.setActivo(true);
        c.setDestacado(dto.getDestacado() != null && dto.getDestacado());
        c.setFechaAlta(LocalDateTime.now());
        c.setCategoria(categoria);
        c.setMarca(dto.getMarca());
        c.setGarantiaMeses(dto.getGarantiaMeses());

        componentes.add(c);

        return convertirDetalle(c);
    }

    public synchronized ComponenteDetalleDto modificar(Long id, ComponenteCrearDto dto) {
        validarDatos(dto);

        Componente componente = null;

        for (Componente c : componentes) {
            if (c.getId().equals(id) && c.getActivo()) {
                componente = c;
                break;
            }
        }

        if (componente == null) {
            throw new ComponenteNoEncontradoException("Componente no encontrado.");
        }

        String sku = dto.getSku().trim().toUpperCase();

        for (Componente c : componentes) {
            if (!c.getId().equals(id) && c.getSku().equals(sku)) {
                throw new ComponenteDuplicadoException("Ya existe un componente con ese SKU.");
            }
        }

        componente.setSku(sku);
        componente.setNombre(dto.getNombre());
        componente.setDescripcion(dto.getDescripcion());
        componente.setPrecio(dto.getPrecio());
        componente.setImagenUrl(dto.getImagenUrl());
        componente.setDestacado(dto.getDestacado() != null && dto.getDestacado());
        componente.setCategoria(obtenerCategoria(dto.getCategoriaId()));
        componente.setMarca(dto.getMarca());
        componente.setGarantiaMeses(dto.getGarantiaMeses());

        return convertirDetalle(componente);
    }

    // RETIRAR, REACTIVAR Y STOCK

    public synchronized void retirar(Long id) {
        for (Componente c : componentes) {
            if (c.getId().equals(id) && c.getActivo()) {
                c.setActivo(false);
                return;
            }
        }

        throw new ComponenteNoEncontradoException("Componente no encontrado.");
    }

    public synchronized ComponenteDetalleDto reactivar(Long id) {
        for (Componente c : componentes) {
            if (c.getId().equals(id)) {
                c.setActivo(true);
                return convertirDetalle(c);
            }
        }

        throw new ComponenteNoEncontradoException("Componente no encontrado.");
    }

    public synchronized ComponenteDetalleDto actualizarStock(Long id, StockDto dto) {
        if (dto == null || dto.getCantidad() == null) {
            throw new DatosInvalidosException("Debes indicar la cantidad.");
        }

        for (Componente c : componentes) {
            if (c.getId().equals(id)) {
                long nuevoStock = (long) c.getStock() + dto.getCantidad();

                if (nuevoStock < 0 || nuevoStock > Integer.MAX_VALUE) {
                    throw new DatosInvalidosException("La cantidad de stock no es válida.");
                }

                c.setStock((int) nuevoStock);
                return convertirDetalle(c);
            }
        }

        throw new ComponenteNoEncontradoException("Componente no encontrado.");
    }

    public synchronized boolean existePorCategoriaId(Long categoriaId) {
        for (Componente c : componentes) {
            if (c.getCategoria().getId().equals(categoriaId)) {
                return true;
            }
        }

        return false;
    }
    // Metodo para devolver si una categoria tiene producto, para eliminar categorias
    public synchronized boolean categoriaTieneProductos(Long categoriaId) {
        for (Componente componente : componentes) {
            if (categoriaId.equals(componente.getCategoria().getId())) {
                return true;
            }
        }
        return false;
    }

    // Metodo para devolver si una categoria tiene producto, para eliminar categorias
    public boolean categoriaTieneProductos(Long categoriaId) {
        for (Componente componente : componentes) {
            if (categoriaId.equals(componente.getCategoria().getId())) {
                return true;
            }
        }
        return false;
    }

    // MÉTODOS AUXILIARES

    private void validarDatos(ComponenteCrearDto dto) {
        if (dto.getSku() == null || dto.getSku().isBlank() ||
                dto.getNombre() == null || dto.getNombre().isBlank() ||
                dto.getPrecio() == null || dto.getPrecio().compareTo(BigDecimal.ZERO) < 0 ||
                dto.getStock() == null || dto.getStock() < 0 ||
                dto.getCategoriaId() == null ||
                dto.getGarantiaMeses() != null && dto.getGarantiaMeses() < 0) {
            throw new DatosInvalidosException("Los datos del componente no son válidos.");
        }
    }

    private Categoria obtenerCategoria(Long id) {
        CategoriaDto dto = categoriaService.buscarCategoria(id);

        return new Categoria(dto.getId(), dto.getNombre(), dto.getResumen());
    }

    private String normalizar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase();
    }

    private ComponenteResumenDto convertirResumen(Componente c) {
        return new ComponenteResumenDto(
                c.getId(), c.getSku(), c.getNombre(), c.getPrecio(),
                c.getStock(), c.getImagenUrl(), c.getDestacado(),
                c.getCategoria().getNombre(), c.getMarca()
        );
    }

    private ComponenteDetalleDto convertirDetalle(Componente c) {
        return new ComponenteDetalleDto(
                c.getId(), c.getSku(), c.getNombre(), c.getDescripcion(),
                c.getPrecio(), c.getStock(), c.getImagenUrl(), c.getActivo(),
                c.getDestacado(), c.getFechaAlta(), c.getCategoria().getId(),
                c.getCategoria().getNombre(), c.getMarca(), c.getGarantiaMeses()
        );
    }
}
