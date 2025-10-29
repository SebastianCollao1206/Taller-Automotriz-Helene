package com.pe.automotriz_helene_back.model;

import com.pe.automotriz_helene_back.model.enun.EstadoAsistencia;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "asistencia")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Asistencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_usuario", nullable = false)
    private User user;

    @Column(name = "hora_entrada", nullable = false)
    private LocalDateTime horaEntrada;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoAsistencia estado;

    @PrePersist
    protected void onCreated(){
        if (horaEntrada == null){
            horaEntrada = LocalDateTime.now();
        }
        if (estado == null){
            calcularEstado();
        }
    }

    private void calcularEstado(){
        LocalTime hora = horaEntrada.toLocalTime();
        LocalTime limitePresente = LocalTime.of(8, 30);
        LocalTime limiteTardanza = LocalTime.of(22, 30); //14:30

        if (hora.isBefore(limitePresente) || hora.equals(limitePresente)){
            this.estado = EstadoAsistencia.PRESENTE;
        } else if (hora.isAfter(limitePresente) &&
                (hora.isBefore(limiteTardanza) || hora.equals(limiteTardanza))){
            this.estado = EstadoAsistencia.TARDANZA;
        } else {
            throw new RuntimeException("El horario de registro ha finalizado (máximo hasta las 2:30 PM)");
        }
    }

    public Asistencia(User user){
        this.user = user;
        this.horaEntrada = LocalDateTime.now();
        calcularEstado();
    }

    public Asistencia(User user, EstadoAsistencia estado){
        this.user = user;
        this.horaEntrada = LocalDateTime.now();
        this.estado = estado;
    }
}
