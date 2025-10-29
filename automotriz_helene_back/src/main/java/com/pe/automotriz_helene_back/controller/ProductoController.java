package com.pe.automotriz_helene_back.controller;

import com.pe.automotriz_helene_back.dto.producto.ActualizarProductoDTO;
import com.pe.automotriz_helene_back.dto.producto.CrearProductoDTO;
import com.pe.automotriz_helene_back.dto.producto.ProductoResponseDTO;
import com.pe.automotriz_helene_back.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
@Slf4j
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping
    public ResponseEntity<List<ProductoResponseDTO>> listarTodos() {
        List<ProductoResponseDTO> productos = productoService.listarTodos();
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/activos")
    public ResponseEntity<List<ProductoResponseDTO>> listarActivos() {
        List<ProductoResponseDTO> productos = productoService.listarActivos();
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponseDTO> buscarPorId(@PathVariable Long id) {
        try {
            ProductoResponseDTO producto = productoService.buscarPorId(id);
            return ResponseEntity.ok(producto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<ProductoResponseDTO> crear(
            @RequestPart("producto") @Valid CrearProductoDTO dto,
            @RequestPart("imagen") MultipartFile imagen
    ) {
        if (imagen == null || imagen.isEmpty()) {
            throw new IllegalArgumentException("La imagen es obligatoria");
        }

        if (!imagen.getContentType().startsWith("image/")) {
            throw new IllegalArgumentException("El archivo debe ser una imagen");
        }

        ProductoResponseDTO producto = productoService.crear(dto, imagen);
        return ResponseEntity.status(HttpStatus.CREATED).body(producto);
    }

    @PatchMapping(path = "/{id}", consumes = {"multipart/form-data"})
    public ResponseEntity<ProductoResponseDTO> actualizar(
            @PathVariable Long id,
            @RequestPart("producto") @Valid ActualizarProductoDTO dto,
            @RequestPart(value = "imagen", required = false) MultipartFile imagen
    ) {
        if (imagen != null && !imagen.isEmpty() && !imagen.getContentType().startsWith("image/")) {
            throw new IllegalArgumentException("El archivo debe ser una imagen");
        }

        ProductoResponseDTO producto = productoService.actualizar(id, dto, imagen);
        return ResponseEntity.ok(producto);
    }

    @PatchMapping("/cambiar-estado/{id}")
    public ResponseEntity<ProductoResponseDTO> cambiarEstado(
            @PathVariable Long id,
            @RequestParam Boolean enabled
    ) {
        ProductoResponseDTO producto = productoService.cambiarEstado(id, enabled);
        return ResponseEntity.ok(producto);
    }

}
