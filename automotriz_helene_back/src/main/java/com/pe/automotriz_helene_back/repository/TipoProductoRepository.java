package com.pe.automotriz_helene_back.repository;

import com.pe.automotriz_helene_back.model.TipoProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TipoProductoRepository extends JpaRepository<TipoProducto, Long> {

    boolean existsByNombre(String nombre);
    List<TipoProducto> findByEnabled(Boolean enabled);

}
