package com.pe.automotriz_helene_back.service;

import com.pe.automotriz_helene_back.dto.tipoProducto.ActualizarTipoProductoDTO;
import com.pe.automotriz_helene_back.dto.tipoProducto.CrearTipoProductoDTO;
import com.pe.automotriz_helene_back.dto.tipoProducto.TipoProductoResponseDTO;
import com.pe.automotriz_helene_back.model.TipoProducto;
import com.pe.automotriz_helene_back.repository.TipoProductoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TipoProductoService {

    private final TipoProductoRepository tipoProductoRepository;

    @Transactional(readOnly = true)
    public List<TipoProductoResponseDTO> listarTodos() {
        return tipoProductoRepository.findAll().stream()
                .map(TipoProductoResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TipoProductoResponseDTO> listarActivos() {
        return tipoProductoRepository.findByEnabled(true).stream()
                .map(TipoProductoResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TipoProductoResponseDTO buscarPorId(Long id) {
        TipoProducto tipoProducto = tipoProductoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de producto no encontrado"));
        return new TipoProductoResponseDTO(tipoProducto);
    }

    @Transactional
    public TipoProductoResponseDTO crear(CrearTipoProductoDTO dto) {
        if (tipoProductoRepository.existsByNombre(dto.getNombre())) {
            throw new IllegalArgumentException("Ya existe un tipo de producto con ese nombre");
        }

        TipoProducto tipoProducto = new TipoProducto(dto.getNombre());
        TipoProducto tipoProductoGuardado = tipoProductoRepository.save(tipoProducto);
        return new TipoProductoResponseDTO(tipoProductoGuardado);
    }

    @Transactional
    public TipoProductoResponseDTO actualizar(Long id, ActualizarTipoProductoDTO dto) {
        TipoProducto tipoProducto = tipoProductoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de producto no encontrado"));

        if (dto.getNombre() != null && !dto.getNombre().trim().isEmpty()) {
            String nombreNuevo = dto.getNombre().trim();
            if (!tipoProducto.getNombre().equals(nombreNuevo) && tipoProductoRepository.existsByNombre(nombreNuevo)) {
                throw new IllegalArgumentException("Ya existe un tipo de producto con ese nombre");
            }
            tipoProducto.setNombre(nombreNuevo);
        }

        if (dto.getEnabled() != null) {
            tipoProducto.setEnabled(dto.getEnabled());
        }

        TipoProducto tipoProductoActualizado = tipoProductoRepository.save(tipoProducto);
        return new TipoProductoResponseDTO(tipoProductoActualizado);
    }

    @Transactional
    public TipoProductoResponseDTO cambiarEstado(Long id, Boolean enabled) {
        TipoProducto tipoProducto = tipoProductoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de producto no encontrado"));

        tipoProducto.setEnabled(enabled);
        TipoProducto tipoProductoActualizado = tipoProductoRepository.save(tipoProducto);

        return new TipoProductoResponseDTO(tipoProductoActualizado);
    }

}
