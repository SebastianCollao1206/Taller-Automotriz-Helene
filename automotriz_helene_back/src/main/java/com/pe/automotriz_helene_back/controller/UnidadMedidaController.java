package com.pe.automotriz_helene_back.controller;

import com.pe.automotriz_helene_back.dto.unidadMedida.ActualizarUnidadMedidaDTO;
import com.pe.automotriz_helene_back.dto.unidadMedida.CrearUnidadMedidaDTO;
import com.pe.automotriz_helene_back.dto.unidadMedida.UnidadMedidaResponseDTO;
import com.pe.automotriz_helene_back.service.UnidadMedidaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/unidades-medida")
@RequiredArgsConstructor
@Slf4j
public class UnidadMedidaController {

    private final UnidadMedidaService unidadMedidaService;

    @GetMapping
    public ResponseEntity<List<UnidadMedidaResponseDTO>> listarTodos() {
        List<UnidadMedidaResponseDTO> unidadesMedida = unidadMedidaService.listarTodos();
        return ResponseEntity.ok(unidadesMedida);
    }

    @GetMapping("/activos")
    public ResponseEntity<List<UnidadMedidaResponseDTO>> listarActivos() {
        List<UnidadMedidaResponseDTO> unidadesMedida = unidadMedidaService.listarActivos();
        return ResponseEntity.ok(unidadesMedida);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UnidadMedidaResponseDTO> buscarPorId(@PathVariable Long id) {
        try {
            UnidadMedidaResponseDTO unidadMedida = unidadMedidaService.buscarPorId(id);
            return ResponseEntity.ok(unidadMedida);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<UnidadMedidaResponseDTO> crear(@RequestBody @Valid CrearUnidadMedidaDTO dto) {
        UnidadMedidaResponseDTO unidadMedida = unidadMedidaService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(unidadMedida);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<UnidadMedidaResponseDTO> actualizar(
            @PathVariable Long id,
            @RequestBody @Valid ActualizarUnidadMedidaDTO dto
    ) {
        UnidadMedidaResponseDTO unidadMedida = unidadMedidaService.actualizar(id, dto);
        return ResponseEntity.ok(unidadMedida);
    }

    @PatchMapping("/cambiar-estado/{id}")
    public ResponseEntity<UnidadMedidaResponseDTO> cambiarEstado(
            @PathVariable Long id,
            @RequestParam Boolean enabled
    ) {
        UnidadMedidaResponseDTO unidadMedida = unidadMedidaService.cambiarEstado(id, enabled);
        return ResponseEntity.ok(unidadMedida);
    }

}
