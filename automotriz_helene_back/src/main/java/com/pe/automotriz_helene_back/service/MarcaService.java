package com.pe.automotriz_helene_back.service;

import com.pe.automotriz_helene_back.dto.marca.ActualizarMarcaDTO;
import com.pe.automotriz_helene_back.dto.marca.CrearMarcaDTO;
import com.pe.automotriz_helene_back.dto.marca.MarcaResponseDTO;
import com.pe.automotriz_helene_back.model.Marca;
import com.pe.automotriz_helene_back.repository.MarcaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MarcaService {

    private final MarcaRepository marcaRepository;

    @Transactional(readOnly = true)
    public List<MarcaResponseDTO> listarTodos() {
        return marcaRepository.findAll().stream()
                .map(MarcaResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MarcaResponseDTO> listarActivos() {
        return marcaRepository.findByEnabled(true).stream()
                .map(MarcaResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MarcaResponseDTO buscarPorId(Long id) {
        Marca marca = marcaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Marca no encontrada"));
        return new MarcaResponseDTO(marca);
    }

    @Transactional
    public MarcaResponseDTO crear(CrearMarcaDTO dto) {
        if (marcaRepository.existsByNombre(dto.getNombre())) {
            throw new IllegalArgumentException("Ya existe una marca con ese nombre");
        }

        Marca marca = new Marca(dto.getNombre());
        Marca marcaGuardada = marcaRepository.save(marca);
        return new MarcaResponseDTO(marcaGuardada);
    }

    @Transactional
    public MarcaResponseDTO actualizar(Long id, ActualizarMarcaDTO dto) {
        Marca marca = marcaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Marca no encontrada"));

        if (dto.getNombre() != null && !dto.getNombre().trim().isEmpty()) {
            String nombreNuevo = dto.getNombre().trim();
            if (!marca.getNombre().equals(nombreNuevo) && marcaRepository.existsByNombre(nombreNuevo)) {
                throw new IllegalArgumentException("Ya existe una marca con ese nombre");
            }
            marca.setNombre(nombreNuevo);
        }

        if (dto.getEnabled() != null) {
            marca.setEnabled(dto.getEnabled());
        }

        Marca marcaActualizada = marcaRepository.save(marca);
        return new MarcaResponseDTO(marcaActualizada);
    }

    @Transactional
    public MarcaResponseDTO cambiarEstado(Long id, Boolean enabled) {
        Marca marca = marcaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Marca no encontrada"));

        marca.setEnabled(enabled);
        Marca marcaActualizada = marcaRepository.save(marca);

        return new MarcaResponseDTO(marcaActualizada);
    }

}
