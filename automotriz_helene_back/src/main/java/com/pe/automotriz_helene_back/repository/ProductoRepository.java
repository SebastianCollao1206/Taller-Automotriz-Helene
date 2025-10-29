package com.pe.automotriz_helene_back.repository;

import com.pe.automotriz_helene_back.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findByEnabled(Boolean enabled);
    boolean existsByNombre(String nombre);
    Optional<Producto> findByNombreAndMarcaIdAndTipoProductoIdAndUnidadMedidaIdAndCantidadTamanio(
            String nombre, Long marcaId, Long tipoProductoId, Long unidadMedidaId, Integer cantidadTamanio);

}
