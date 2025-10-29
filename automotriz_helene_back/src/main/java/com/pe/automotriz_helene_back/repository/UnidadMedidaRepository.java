package com.pe.automotriz_helene_back.repository;

import com.pe.automotriz_helene_back.model.UnidadMedida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UnidadMedidaRepository extends JpaRepository<UnidadMedida, Long> {

    boolean existsByNombre(String nombre);
    List<UnidadMedida> findByEnabled(Boolean enabled);

}
