package com.pe.automotriz_helene_back.controller;

import com.pe.automotriz_helene_back.dto.proveedor.ActualizarProveedorDTO;
import com.pe.automotriz_helene_back.dto.proveedor.CrearProveedorDTO;
import com.pe.automotriz_helene_back.dto.proveedor.ProveedorResponseDTO;
import com.pe.automotriz_helene_back.service.ProveedorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proveedores")
@RequiredArgsConstructor
@Slf4j
public class ProveedorController {

    private final ProveedorService proveedorService;

    @GetMapping
    public ResponseEntity<List<ProveedorResponseDTO>> listarTodos() {
        List<ProveedorResponseDTO> proveedores = proveedorService.listarTodos();
        return ResponseEntity.ok(proveedores);
    }

    @GetMapping("/activos")
    public ResponseEntity<List<ProveedorResponseDTO>> listarActivos() {
        List<ProveedorResponseDTO> proveedores = proveedorService.listarActivos();
        return ResponseEntity.ok(proveedores);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProveedorResponseDTO> buscarPorId(@PathVariable Long id) {
        try {
            ProveedorResponseDTO proveedor = proveedorService.buscarPorId(id);
            return ResponseEntity.ok(proveedor);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/crear")
    public ResponseEntity<ProveedorResponseDTO> crearProveedor(@RequestBody @Valid CrearProveedorDTO dto) {
        ProveedorResponseDTO proveedor = proveedorService.crearProveedor(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(proveedor);
    }

    @PatchMapping("/actualizar/{id}")
    public ResponseEntity<ProveedorResponseDTO> actualizarProveedor(
            @PathVariable Long id,
            @RequestBody @Valid ActualizarProveedorDTO dto
    ) {
        ProveedorResponseDTO proveedor = proveedorService.actualizarProveedor(id, dto);
        return ResponseEntity.ok(proveedor);
    }

    @PatchMapping("/cambiar-estado/{id}")
    public ResponseEntity<ProveedorResponseDTO> cambiarEstado(
            @PathVariable Long id,
            @RequestParam Boolean enabled
    ) {
        ProveedorResponseDTO proveedor = proveedorService.cambiarEstado(id, enabled);
        return ResponseEntity.ok(proveedor);
    }

}
