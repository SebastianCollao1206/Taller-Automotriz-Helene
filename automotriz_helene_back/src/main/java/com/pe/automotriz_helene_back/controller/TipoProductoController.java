package com.pe.automotriz_helene_back.controller;

import com.pe.automotriz_helene_back.dto.tipoProducto.ActualizarTipoProductoDTO;
import com.pe.automotriz_helene_back.dto.tipoProducto.CrearTipoProductoDTO;
import com.pe.automotriz_helene_back.dto.tipoProducto.TipoProductoResponseDTO;
import com.pe.automotriz_helene_back.service.TipoProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tipos-producto")
@RequiredArgsConstructor
@Slf4j
public class TipoProductoController {

    private final TipoProductoService tipoProductoService;

    @GetMapping
    public ResponseEntity<List<TipoProductoResponseDTO>> listarTodos() {
        List<TipoProductoResponseDTO> tiposProducto = tipoProductoService.listarTodos();
        return ResponseEntity.ok(tiposProducto);
    }

    @GetMapping("/activos")
    public ResponseEntity<List<TipoProductoResponseDTO>> listarActivos() {
        List<TipoProductoResponseDTO> tiposProducto = tipoProductoService.listarActivos();
        return ResponseEntity.ok(tiposProducto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipoProductoResponseDTO> buscarPorId(@PathVariable Long id) {
        try {
            TipoProductoResponseDTO tipoProducto = tipoProductoService.buscarPorId(id);
            return ResponseEntity.ok(tipoProducto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<TipoProductoResponseDTO> crear(@RequestBody @Valid CrearTipoProductoDTO dto) {
        TipoProductoResponseDTO tipoProducto = tipoProductoService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(tipoProducto);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TipoProductoResponseDTO> actualizar(
            @PathVariable Long id,
            @RequestBody @Valid ActualizarTipoProductoDTO dto
    ) {
        TipoProductoResponseDTO tipoProducto = tipoProductoService.actualizar(id, dto);
        return ResponseEntity.ok(tipoProducto);
    }

    @PatchMapping("/cambiar-estado/{id}")
    public ResponseEntity<TipoProductoResponseDTO> cambiarEstado(
            @PathVariable Long id,
            @RequestParam Boolean enabled
    ) {
        TipoProductoResponseDTO tipoProducto = tipoProductoService.cambiarEstado(id, enabled);
        return ResponseEntity.ok(tipoProducto);
    }

}
