package com.pe.automotriz_helene_back.repository;

import com.pe.automotriz_helene_back.model.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {

    boolean existsByEmail(String email);
    boolean existsByRuc(String ruc);
    List<Proveedor> findByEnabledTrue();

}
