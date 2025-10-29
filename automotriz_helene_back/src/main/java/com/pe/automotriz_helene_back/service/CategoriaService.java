package com.pe.automotriz_helene_back.service;

import com.pe.automotriz_helene_back.dto.categoria.ActualizarCategoriaDTO;
import com.pe.automotriz_helene_back.dto.categoria.CategoriaResponseDTO;
import com.pe.automotriz_helene_back.dto.categoria.CrearCategoriaDTO;
import com.pe.automotriz_helene_back.model.Categoria;
import com.pe.automotriz_helene_back.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    @Transactional(readOnly = true)
    public List<CategoriaResponseDTO> listarTodos() {
        return categoriaRepository.findAll().stream()
                .map(CategoriaResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponseDTO> listarActivos() {
        return categoriaRepository.findByEnabled(true).stream()
                .map(CategoriaResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CategoriaResponseDTO buscarPorId(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada"));
        return new CategoriaResponseDTO(categoria);
    }

    @Transactional
    public CategoriaResponseDTO crear(CrearCategoriaDTO dto) {
        if (categoriaRepository.existsByNombre(dto.getNombre())) {
            throw new IllegalArgumentException("Ya existe una categoría con ese nombre");
        }

        Categoria categoria = new Categoria(dto.getNombre());
        Categoria categoriaGuardada = categoriaRepository.save(categoria);
        return new CategoriaResponseDTO(categoriaGuardada);
    }

    @Transactional
    public CategoriaResponseDTO actualizar(Long id, ActualizarCategoriaDTO dto) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada"));

        if (dto.getNombre() != null && !dto.getNombre().trim().isEmpty()) {
            String nombreNuevo = dto.getNombre().trim();
            if (!categoria.getNombre().equals(nombreNuevo) && categoriaRepository.existsByNombre(nombreNuevo)) {
                throw new IllegalArgumentException("Ya existe una categoría con ese nombre");
            }
            categoria.setNombre(nombreNuevo);
        }

        if (dto.getEnabled() != null) {
            categoria.setEnabled(dto.getEnabled());
        }

        Categoria categoriaActualizada = categoriaRepository.save(categoria);
        return new CategoriaResponseDTO(categoriaActualizada);
    }

    @Transactional
    public CategoriaResponseDTO cambiarEstado(Long id, Boolean enabled) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada"));

        categoria.setEnabled(enabled);
        Categoria categoriaActualizada = categoriaRepository.save(categoria);

        return new CategoriaResponseDTO(categoriaActualizada);
    }

}
