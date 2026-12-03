package com.opt_daw.tienda_informatica.controller;

import com.opt_daw.tienda_informatica.dto.CategoriaCrearDto;
import com.opt_daw.tienda_informatica.dto.CategoriaDto;
import com.opt_daw.tienda_informatica.exception.CategoriaConProductosException;
import com.opt_daw.tienda_informatica.service.CategoriaService;
import com.opt_daw.tienda_informatica.service.ComponenteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CategoriaController {
    private final CategoriaService categoriaService;
    private final ComponenteService componenteService;

    public CategoriaController(CategoriaService categoriaService, ComponenteService componenteService) {
        this.categoriaService = categoriaService;
        this.componenteService = componenteService;
    }

    @GetMapping("/categorias")
    public ResponseEntity<List<CategoriaDto>> listarCategorias() {
        return ResponseEntity.ok(categoriaService.listarCategorias());
    }

    @GetMapping("/categorias/{id}")
    public ResponseEntity<CategoriaDto> buscarCategoria(@PathVariable Long id) {
        return ResponseEntity.ok(categoriaService.buscarCategoria(id));
    }

    @GetMapping("/admin/categorias")
    public ResponseEntity<List<CategoriaDto>> listarCategoriasAdmin() {
        return ResponseEntity.ok(categoriaService.listarCategorias());
    }

    @PostMapping("/admin/categorias")
    public ResponseEntity<CategoriaDto> crearCategoria(@RequestBody CategoriaCrearDto categoriaCrearDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.crearCategoria(categoriaCrearDto));
    }

    @PutMapping("/admin/categorias/{id}")
    public ResponseEntity<CategoriaDto> modificarCategoria(
            @RequestBody CategoriaCrearDto categoriaCrearDto,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(categoriaService.modificarCategoria(id, categoriaCrearDto));
    }

    @DeleteMapping("/admin/categorias/{id}")
    public ResponseEntity<Void> eliminarCategoria(@PathVariable Long id) {
        // Revisamos que la categoria no tenga productos
        if (componenteService.categoriaTieneProductos(id)) {
            throw new CategoriaConProductosException("No se puede eliminar la categoria porque tiene productos asociados.");
        }

        categoriaService.eliminarCategoria(id);
        return ResponseEntity.noContent().build();
    }
}