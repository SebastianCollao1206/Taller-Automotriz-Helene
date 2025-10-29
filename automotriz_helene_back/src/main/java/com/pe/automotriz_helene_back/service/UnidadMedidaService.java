package com.pe.automotriz_helene_back.service;

import com.pe.automotriz_helene_back.dto.unidadMedida.ActualizarUnidadMedidaDTO;
import com.pe.automotriz_helene_back.dto.unidadMedida.CrearUnidadMedidaDTO;
import com.pe.automotriz_helene_back.dto.unidadMedida.UnidadMedidaResponseDTO;
import com.pe.automotriz_helene_back.model.UnidadMedida;
import com.pe.automotriz_helene_back.repository.UnidadMedidaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UnidadMedidaService {

    private final UnidadMedidaRepository unidadMedidaRepository;

    @Transactional(readOnly = true)
    public List<UnidadMedidaResponseDTO> listarTodos() {
        return unidadMedidaRepository.findAll().stream()
                .map(UnidadMedidaResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UnidadMedidaResponseDTO> listarActivos() {
        return unidadMedidaRepository.findByEnabled(true).stream()
                .map(UnidadMedidaResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UnidadMedidaResponseDTO buscarPorId(Long id) {
        UnidadMedida unidadMedida = unidadMedidaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Unidad de medida no encontrada"));
        return new UnidadMedidaResponseDTO(unidadMedida);
    }

    @Transactional
    public UnidadMedidaResponseDTO crear(CrearUnidadMedidaDTO dto) {
        if (unidadMedidaRepository.existsByNombre(dto.getNombre())) {
            throw new IllegalArgumentException("Ya existe una unidad de medida con ese nombre");
        }

        UnidadMedida unidadMedida = new UnidadMedida(dto.getNombre());
        UnidadMedida unidadMedidaGuardada = unidadMedidaRepository.save(unidadMedida);
        return new UnidadMedidaResponseDTO(unidadMedidaGuardada);
    }

    @Transactional
    public UnidadMedidaResponseDTO actualizar(Long id, ActualizarUnidadMedidaDTO dto) {
        UnidadMedida unidadMedida = unidadMedidaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Unidad de medida no encontrada"));

        if (dto.getNombre() != null && !dto.getNombre().trim().isEmpty()) {
            String nombreNuevo = dto.getNombre().trim();
            if (!unidadMedida.getNombre().equals(nombreNuevo) && unidadMedidaRepository.existsByNombre(nombreNuevo)) {
                throw new IllegalArgumentException("Ya existe una unidad de medida con ese nombre");
            }
            unidadMedida.setNombre(nombreNuevo);
        }

        if (dto.getEnabled() != null) {
            unidadMedida.setEnabled(dto.getEnabled());
        }

        UnidadMedida unidadMedidaActualizada = unidadMedidaRepository.save(unidadMedida);
        return new UnidadMedidaResponseDTO(unidadMedidaActualizada);
    }

    @Transactional
    public UnidadMedidaResponseDTO cambiarEstado(Long id, Boolean enabled) {
        UnidadMedida unidadMedida = unidadMedidaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Unidad de medida no encontrada"));

        unidadMedida.setEnabled(enabled);
        UnidadMedida unidadMedidaActualizada = unidadMedidaRepository.save(unidadMedida);

        return new UnidadMedidaResponseDTO(unidadMedidaActualizada);
    }

}
