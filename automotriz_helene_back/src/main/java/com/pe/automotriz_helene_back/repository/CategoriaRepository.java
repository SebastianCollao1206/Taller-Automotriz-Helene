package com.pe.automotriz_helene_back.repository;

import com.pe.automotriz_helene_back.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    boolean existsByNombre(String nombre);
    List<Categoria> findByEnabled(Boolean enabled);

}
