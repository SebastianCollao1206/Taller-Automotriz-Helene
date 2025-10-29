package com.pe.automotriz_helene_back.controller;

import com.pe.automotriz_helene_back.dto.categoria.ActualizarCategoriaDTO;
import com.pe.automotriz_helene_back.dto.categoria.CategoriaResponseDTO;
import com.pe.automotriz_helene_back.dto.categoria.CrearCategoriaDTO;
import com.pe.automotriz_helene_back.service.CategoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
@Slf4j
public class CategoriaController {

    private final CategoriaService categoriaService;

    @GetMapping
    public ResponseEntity<List<CategoriaResponseDTO>> listarTodos() {
        List<CategoriaResponseDTO> categorias = categoriaService.listarTodos();
        return ResponseEntity.ok(categorias);
    }

    @GetMapping("/activos")
    public ResponseEntity<List<CategoriaResponseDTO>> listarActivos() {
        List<CategoriaResponseDTO> categorias = categoriaService.listarActivos();
        return ResponseEntity.ok(categorias);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaResponseDTO> buscarPorId(@PathVariable Long id) {
        try {
            CategoriaResponseDTO categoria = categoriaService.buscarPorId(id);
            return ResponseEntity.ok(categoria);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<CategoriaResponseDTO> crear(@RequestBody @Valid CrearCategoriaDTO dto) {
        CategoriaResponseDTO categoria = categoriaService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(categoria);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CategoriaResponseDTO> actualizar(
            @PathVariable Long id,
            @RequestBody @Valid ActualizarCategoriaDTO dto
    ) {
        CategoriaResponseDTO categoria = categoriaService.actualizar(id, dto);
        return ResponseEntity.ok(categoria);
    }

    @PatchMapping("/cambiar-estado/{id}")
    public ResponseEntity<CategoriaResponseDTO> cambiarEstado(
            @PathVariable Long id,
            @RequestParam Boolean enabled
    ) {
        CategoriaResponseDTO categoria = categoriaService.cambiarEstado(id, enabled);
        return ResponseEntity.ok(categoria);
    }

}
