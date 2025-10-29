package com.pe.automotriz_helene_back.service;

import com.pe.automotriz_helene_back.dto.proveedor.ActualizarProveedorDTO;
import com.pe.automotriz_helene_back.dto.proveedor.CrearProveedorDTO;
import com.pe.automotriz_helene_back.dto.proveedor.ProveedorResponseDTO;
import com.pe.automotriz_helene_back.model.Proveedor;
import com.pe.automotriz_helene_back.repository.ProveedorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProveedorService {

    private final ProveedorRepository proveedorRepository;

    @Transactional(readOnly = true)
    public List<ProveedorResponseDTO> listarTodos() {
        return proveedorRepository.findAll().stream()
                .map(ProveedorResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProveedorResponseDTO> listarActivos() {
        return proveedorRepository.findByEnabledTrue().stream()
                .map(ProveedorResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProveedorResponseDTO buscarPorId(Long id) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proveedor no encontrado"));
        return new ProveedorResponseDTO(proveedor);
    }

    @Transactional
    public ProveedorResponseDTO crearProveedor(CrearProveedorDTO dto) {
        if (proveedorRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("El email ya está registrado");
        }
        if (proveedorRepository.existsByRuc(dto.getRuc())) {
            throw new IllegalArgumentException("El RUC ya está registrado");
        }

        Proveedor proveedor = new Proveedor(
                dto.getNombre(),
                dto.getTelefono(),
                dto.getEmail(),
                dto.getDireccion(),
                dto.getRuc()
        );

        Proveedor proveedorGuardado = proveedorRepository.save(proveedor);
        return new ProveedorResponseDTO(proveedorGuardado);
    }

    @Transactional
    public ProveedorResponseDTO actualizarProveedor(Long id, ActualizarProveedorDTO dto) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proveedor no encontrado"));

        if (dto.getNombre() != null && !dto.getNombre().trim().isEmpty()) {
            proveedor.setNombre(dto.getNombre().trim());
        }

        if (dto.getTelefono() != null && !dto.getTelefono().trim().isEmpty()) {
            proveedor.setTelefono(dto.getTelefono().trim());
        }

        if (dto.getEmail() != null && !dto.getEmail().trim().isEmpty()) {
            String emailNuevo = dto.getEmail().trim();
            if (!proveedor.getEmail().equals(emailNuevo) && proveedorRepository.existsByEmail(emailNuevo)) {
                throw new IllegalArgumentException("El email ya está en uso");
            }
            proveedor.setEmail(emailNuevo);
        }

        if (dto.getDireccion() != null && !dto.getDireccion().trim().isEmpty()) {
            proveedor.setDireccion(dto.getDireccion().trim());
        }

        if (dto.getEnabled() != null) {
            proveedor.setEnabled(dto.getEnabled());
        }

        Proveedor proveedorActualizado = proveedorRepository.save(proveedor);
        return new ProveedorResponseDTO(proveedorActualizado);
    }

    @Transactional
    public ProveedorResponseDTO cambiarEstado(Long id, Boolean enabled) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proveedor no encontrado"));

        proveedor.setEnabled(enabled);
        Proveedor proveedorActualizado = proveedorRepository.save(proveedor);

        return new ProveedorResponseDTO(proveedorActualizado);
    }

}
