package com.pe.automotriz_helene_back.repository;

import com.pe.automotriz_helene_back.model.Marca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MarcaRepository extends JpaRepository<Marca, Long> {

    boolean existsByNombre(String nombre);
    List<Marca> findByEnabled(Boolean enabled);

}
