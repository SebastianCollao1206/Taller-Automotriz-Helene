package com.pe.automotriz_helene_back.repository;

import com.pe.automotriz_helene_back.model.Asistencia;
import com.pe.automotriz_helene_back.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AsistenciaRepository extends JpaRepository<Asistencia, Long> {

    List<Asistencia> findByUser(User user);
    List<Asistencia> findByUserId(Long userId);

    boolean existsByUserAndHoraEntradaBetween(
            User user,
            LocalDateTime inicio,
            LocalDateTime fin
    );

    //Obtiene la lista de usuarios que registraron asistencia en un rango de fechas
    @Query("SELECT DISTINCT a.user FROM Asistencia a " +
            "WHERE a.horaEntrada BETWEEN :inicio AND :fin")
    List<User> findUsuariosConAsistenciaEnFecha(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin
    );

    //Obtiene todas las asistencias en un rango de fechas ordenadas por hora
    List<Asistencia> findByHoraEntradaBetweenOrderByHoraEntradaAsc(
            LocalDateTime inicio,
            LocalDateTime fin
    );

}
