package com.pe.automotriz_helene_back.service;

import com.pe.automotriz_helene_back.model.Role;
import com.pe.automotriz_helene_back.repository.RoleRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class RoleService {
    private final RoleRepository roleRepository;

    @Transactional(readOnly = true)
    public List<Role> listarTodos() {
        return roleRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Role> buscarPorId(Long id) {
        return roleRepository.findById(id);
    }
}
