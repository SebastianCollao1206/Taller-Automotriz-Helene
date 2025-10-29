package com.pe.automotriz_helene_back.controller;

import com.pe.automotriz_helene_back.dto.marca.ActualizarMarcaDTO;
import com.pe.automotriz_helene_back.dto.marca.CrearMarcaDTO;
import com.pe.automotriz_helene_back.dto.marca.MarcaResponseDTO;
import com.pe.automotriz_helene_back.service.MarcaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/marcas")
@RequiredArgsConstructor
@Slf4j
public class MarcaController {

    private final MarcaService marcaService;

    @GetMapping
    public ResponseEntity<List<MarcaResponseDTO>> listarTodos() {
        List<MarcaResponseDTO> marcas = marcaService.listarTodos();
        return ResponseEntity.ok(marcas);
    }

    @GetMapping("/activos")
    public ResponseEntity<List<MarcaResponseDTO>> listarActivos() {
        List<MarcaResponseDTO> marcas = marcaService.listarActivos();
        return ResponseEntity.ok(marcas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MarcaResponseDTO> buscarPorId(@PathVariable Long id) {
        try {
            MarcaResponseDTO marca = marcaService.buscarPorId(id);
            return ResponseEntity.ok(marca);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<MarcaResponseDTO> crear(@RequestBody @Valid CrearMarcaDTO dto) {
        MarcaResponseDTO marca = marcaService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(marca);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<MarcaResponseDTO> actualizar(
            @PathVariable Long id,
            @RequestBody @Valid ActualizarMarcaDTO dto
    ) {
        MarcaResponseDTO marca = marcaService.actualizar(id, dto);
        return ResponseEntity.ok(marca);
    }

    @PatchMapping("/cambiar-estado/{id}")
    public ResponseEntity<MarcaResponseDTO> cambiarEstado(
            @PathVariable Long id,
            @RequestParam Boolean enabled
    ) {
        MarcaResponseDTO marca = marcaService.cambiarEstado(id, enabled);
        return ResponseEntity.ok(marca);
    }

}
