package com.opt_daw.tienda_informatica.service;

import com.opt_daw.tienda_informatica.dto.*;
import com.opt_daw.tienda_informatica.enums.DireccionOrden;
import com.opt_daw.tienda_informatica.enums.OrdenarPor;
import com.opt_daw.tienda_informatica.exception.*;
import com.opt_daw.tienda_informatica.model.Componente;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.Objects;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ComponenteService {

    // Datos de ejemplo: 12 productos (uno sin stock, uno retirado y varios destacados)
    private final List<Componente> componentes = new ArrayList<>(List.of(
            new Componente(1L, "GPU-001", "NVIDIA RTX 4060", "Tarjeta gráfica de 8 GB GDDR6.", new BigDecimal("299.99"), 15, "https://dlcdnwebimgs.asus.com/gain/63274cba-e969-4541-84c6-3f344b059266/w692", true, true, LocalDateTime.now().minusDays(37), 1L, "NVIDIA", 36),
            new Componente(2L, "GPU-002", "AMD Radeon RX 7700 XT", "Tarjeta gráfica de 12 GB GDDR6.", new BigDecimal("429.99"), 8, "https://s13emagst.akamaized.net/products/60144/60143618/images/res_17effbb3615e76d1b6338699480a2904.jpg", true, false, LocalDateTime.now().minusDays(34), 1L, "AMD", 36),
            new Componente(3L, "GPU-003", "NVIDIA RTX 4070 Super", "Tarjeta gráfica de 12 GB GDDR6X.", new BigDecimal("599.99"), 3, "https://thumb.pccomponentes.com/w-530-530/articles/1081/10810491/1558-msi-geforce-rtx-4070-super-ventus-2x-oc-12gb-gddr6x-dlss3.jpg", true, true, LocalDateTime.now().minusDays(31), 1L, "NVIDIA", 36),
            new Componente(4L, "SSD-001", "Samsung 990 PRO 1TB", "Unidad SSD NVMe M.2 PCIe 4.0.", new BigDecimal("109.99"), 20, "https://www.jumbo-computer.com/cdn/shop/files/tw-990pro-nvme-m2-ssd-mz-v9p1t0bw-534292579_1600x.png?v=1739431940", true, true, LocalDateTime.now().minusDays(28), 2L, "Samsung", 60),
            new Componente(5L, "SSD-002", "Kingston NV2 1TB", "Unidad SSD NVMe M.2 de 1 TB.", new BigDecimal("59.99"), 30, "https://img.ep-cdn.com/i/500/500/xw/xwrjgqmetzubodcfphik/kingston-1tb-m-2-nvme-snv2s-1000g-ssd-nv2-series-ssd-hard-disk-cene.jpg", true, false, LocalDateTime.now().minusDays(25), 2L, "Kingston", 36),
            new Componente(6L, "SSD-003", "Crucial MX500 500GB", "Unidad SSD SATA de 2,5 pulgadas.", new BigDecimal("44.99"), 0, "https://i.ebayimg.com/images/g/xa0AAOSwDypeTwUa/s-l1200.jpg", true, false, LocalDateTime.now().minusDays(22), 2L, "Crucial", 60),
            new Componente(7L, "PER-001", "Logitech G502 HERO", "Ratón gaming con sensor óptico.", new BigDecimal("49.99"), 25, "https://static.gamesmen.com.au/media/catalog/product/cache/43c1b9e48526c06c9c8010675100b71d/l/o/logitech_g502_hero_high_performance_gaming_mouse_1_.jpg", true, true, LocalDateTime.now().minusDays(19), 3L, "Logitech", 36),
            new Componente(8L, "PER-002", "Corsair K70 RGB", "Teclado mecánico con iluminación RGB.", new BigDecimal("129.99"), 10, "https://www.pbtech.co.nz/imgprod/K/E/KEYCOR9109414__1.jpg", true, false, LocalDateTime.now().minusDays(16), 3L, "Corsair", 36),
            new Componente(9L, "PER-003", "HyperX Cloud II", "Auriculares gaming con micrófono.", new BigDecimal("79.99"), 2, "https://phucanhcdn.com/media/product/45742_hea_hp_4p5m0aa_a.jpg", true, false, LocalDateTime.now().minusDays(13), 3L, "HyperX", 36),
            new Componente(10L, "SSD-004", "WD Black SN850X 2TB", "Unidad SSD NVMe M.2 PCIe 4.0 de 2 TB.", new BigDecimal("189.99"), 5, "https://thumb.pccomponentes.com/w-530-530/articles/1058/10582474/1646-wd-black-sn850x-2tb-disco-ssd-7300mb-s-nvme-pcie-40-m2-gen4-16gt-s.jpg", true, true, LocalDateTime.now().minusDays(10), 2L, "Western Digital", 60),
            new Componente(11L, "PER-004", "Razer DeathAdder V3 Pro", "Ratón inalámbrico ultraligero para esports.", new BigDecimal("149.99"), 12, "https://m.media-amazon.com/images/I/71ohoFWDWYL._AC_SY300_SX300_QL70_ML2_.jpg", true, false, LocalDateTime.now().minusDays(7), 3L, "Razer", 24),
            // Producto retirado del catalogo (activo = false)
            new Componente(12L, "GPU-004", "NVIDIA GTX 1660 Super", "Tarjeta gráfica de 6 GB GDDR6 (descatalogada).", new BigDecimal("219.99"), 4, "https://thumb.pccomponentes.com/w-530-530/articles/24/245161/1890-gigabyte-geforce-gtx-1660-super-oc-6gb-gddr6-comprar.jpg", false, false, LocalDateTime.now().minusDays(4), 1L, "NVIDIA", 24)));

    private Long id = 12L;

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
        categoriaService.buscarCategoria(categoriaId);
        List<ComponenteResumenDto> lista = new ArrayList<>();

        for (Componente c : componentes) {
            if (c.getActivo() && c.getCategoriaId().equals(categoriaId)) {
                lista.add(convertirResumen(c));
            }
        }

        return lista;
    }

    public synchronized List<ComponenteResumenDto> listarStockBajo(int umbral) {
        if (umbral < 0) {
            throw new DatosInvalidosException("El umbral no puede ser negativo.");
        }

        List<ComponenteResumenDto> lista = new ArrayList<>();

        for (Componente c : componentes) {
            if (c.getActivo() && c.getStock() <= umbral) {
                lista.add(convertirResumen(c));
            }
        }

        return lista;
    }
    //FILTROS

    public synchronized List<ComponenteResumenDto> filtrar(ComponenteFiltroDto filtro) {
        if (filtro.getPrecioMin() != null && filtro.getPrecioMax() != null
                && filtro.getPrecioMin().compareTo(filtro.getPrecioMax()) > 0) {
            throw new DatosInvalidosException("El precio mínimo no puede ser mayor que el precio máximo.");
        }

        String orden = filtro.getOrden() == null ? "NOMBRE" : filtro.getOrden();
        String direccion = filtro.getDireccion() == null ? "ASC" : filtro.getDireccion();

        OrdenarPor tipo;
        DireccionOrden sentido;

        try {
            tipo = OrdenarPor.valueOf(orden.toUpperCase());
            sentido = DireccionOrden.valueOf(direccion.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new DatosInvalidosException("Ordenación no válida.");
        }

        Comparator<Componente> base = switch (tipo) {
            case NOMBRE -> Comparator.comparing(Componente::getNombre, String.CASE_INSENSITIVE_ORDER);
            case PRECIO -> Comparator.comparing(Componente::getPrecio);
            case NOVEDAD -> Comparator.comparing(Componente::getFechaAlta);
        };
        Comparator<Componente> comparador = sentido == DireccionOrden.DESC ? base.reversed() : base;

        String texto = (filtro.getQ() == null || filtro.getQ().isBlank())
                ? null
                : normalizar(filtro.getQ());

        return componentes.stream()
                .filter(Componente::getActivo)
                .filter(c -> filtro.getCategoriaId() == null
                        || c.getCategoriaId().equals(filtro.getCategoriaId()))
                .filter(c -> filtro.getPrecioMin() == null
                        || c.getPrecio().compareTo(filtro.getPrecioMin()) >= 0)
                .filter(c -> filtro.getPrecioMax() == null
                        || c.getPrecio().compareTo(filtro.getPrecioMax()) <= 0)
                .filter(c -> filtro.getSoloDisponibles() == null
                        || filtro.getSoloDisponibles() == (c.getStock() > 0))
                .filter(c -> filtro.getMarca() == null || filtro.getMarca().equalsIgnoreCase(c.getMarca()))
                .filter(c -> texto == null || normalizar(textoBusqueda(c)).contains(texto))
                .sorted(comparador)
                .map(this::convertirResumen)
                .toList();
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

        // Si la categoria no existe lanza el 404
        categoriaService.buscarCategoria(dto.getCategoriaId());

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
        c.setCategoriaId(dto.getCategoriaId());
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

        // Validamos la categoria antes de modificar nada
        categoriaService.buscarCategoria(dto.getCategoriaId());

        componente.setSku(sku);
        componente.setNombre(dto.getNombre());
        componente.setDescripcion(dto.getDescripcion());
        componente.setPrecio(dto.getPrecio());
        componente.setImagenUrl(dto.getImagenUrl());
        componente.setDestacado(dto.getDestacado() != null && dto.getDestacado());
        componente.setCategoriaId(dto.getCategoriaId());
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

                if (nuevoStock < 0) {
                    throw new StockInsuficienteException("El stock no puede quedar en negativo.");
                }

                if (nuevoStock > Integer.MAX_VALUE) {
                    throw new DatosInvalidosException("La cantidad de stock no es válida.");
                }

                c.setStock((int) nuevoStock);
                return convertirDetalle(c);
            }
        }

        throw new ComponenteNoEncontradoException("Componente no encontrado.");
    }

    // Eliminar una categoria, solo si no tiene productos asociados
    public synchronized void eliminarCategoria(Long categoriaId) {
        // Si la categoria no existe lanza el 404
        categoriaService.buscarCategoria(categoriaId);

        if (categoriaTieneProductos(categoriaId)) {
            throw new CategoriaConProductosException(
                    "No se puede eliminar la categoria porque tiene productos asociados.");
        }
        categoriaService.eliminarCategoria(categoriaId);
    }

    // Devuelve si una categoria tiene productos
    private synchronized boolean categoriaTieneProductos(Long categoriaId) {
        for (Componente componente : componentes) {
            if (categoriaId.equals(componente.getCategoriaId())) {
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
    private String nombreCategoria(Componente c) {
        return categoriaService.buscarCategoria(c.getCategoriaId()).getNombre();
    }
    private String textoBusqueda(Componente c) {
        return c.getNombre() + " "
                + Objects.toString(c.getDescripcion(), "") + " "
                + Objects.toString(c.getMarca(), "") + " "
                + c.getSku();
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
                nombreCategoria(c), c.getMarca()
        );
    }

    private ComponenteDetalleDto convertirDetalle(Componente c) {
        return new ComponenteDetalleDto(
                c.getId(), c.getSku(), c.getNombre(), c.getDescripcion(),
                c.getPrecio(), c.getStock(), c.getImagenUrl(), c.getActivo(),
                c.getDestacado(), c.getFechaAlta(), c.getCategoriaId(),
                nombreCategoria(c), c.getMarca(), c.getGarantiaMeses()
        );
    }
}