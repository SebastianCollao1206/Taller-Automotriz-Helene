package com.pe.automotriz_helene_back.service;

import com.pe.automotriz_helene_back.model.Asistencia;
import com.pe.automotriz_helene_back.model.User;
import com.pe.automotriz_helene_back.model.enun.EstadoAsistencia;
import com.pe.automotriz_helene_back.repository.AsistenciaRepository;
import com.pe.automotriz_helene_back.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AsistenciaService {

    private final AsistenciaRepository asistenciaRepository;
    private final UserRepository userRepository;

    @Value("${python.api.url}")
    private String pythonApiUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public Map<String, Object> reconocerUsuario(String imagenBase64) {
        LocalTime horaActual = LocalTime.now();
        LocalTime horaLimite = LocalTime.of(22, 30); // 14:30 PM

        if (horaActual.isAfter(horaLimite)) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("mensaje", "El horario de registro ha finalizado (máximo hasta las 7:30 PM)");
            return errorResponse;
        }

        try {
            String url = pythonApiUrl + "/api/reconocer-rostro";

            Map<String, Object> request = new HashMap<>();
            request.put("imagen", imagenBase64);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            } else {
                throw new RuntimeException("Error al reconocer usuario");
            }

        } catch (Exception e) {
            throw new RuntimeException("No se pudo reconocer el rostro: " + e.getMessage());
        }
    }

    public Map<String, Object> verificarParpadeo(String imagenBase64) {
        try {
            String url = pythonApiUrl + "/api/verificar-parpadeo";

            Map<String, Object> request = new HashMap<>();
            request.put("imagen", imagenBase64);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            } else {
                throw new RuntimeException("Error al verificar parpadeo");
            }

        } catch (Exception e) {
            throw new RuntimeException("No se pudo verificar parpadeo: " + e.getMessage());
        }
    }

    public void reiniciarParpadeos() {
        try {
            String url = pythonApiUrl + "/api/reiniciar-parpadeos";
            restTemplate.postForEntity(url, null, Map.class);
        } catch (Exception e) {
            log.warn("No se pudo reiniciar parpadeos: {}", e.getMessage());
        }
    }

    @Transactional
    public Asistencia registrarAsistencia(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        LocalTime horaActual = LocalTime.now();
        LocalTime horaLimite = LocalTime.of(22, 30); // 14:30 PM

        if (horaActual.isAfter(horaLimite)) {
            throw new RuntimeException("El horario de registro ha finalizado (máximo hasta las 2:30 PM)");
        }

        LocalDate hoy = LocalDate.now();
        LocalDateTime inicioDelDia = hoy.atStartOfDay();
        LocalDateTime finDelDia = hoy.atTime(23, 59, 59);

        boolean yaMarco = asistenciaRepository.existsByUserAndHoraEntradaBetween(
                user, inicioDelDia, finDelDia
        );

        if (yaMarco) {
            throw new RuntimeException("Ya registraste tu asistencia hoy");
        }

        Asistencia asistencia = new Asistencia(user);
        return asistenciaRepository.save(asistencia);
    }

    /**
     * TAREA PROGRAMADA
     */
    @Scheduled(cron = "0 30 17 * * ?")
    @Transactional
    public void marcarFaltasAutomaticas() {

        LocalDate hoy = LocalDate.now();
        LocalDateTime inicioDelDia = hoy.atStartOfDay();
        LocalDateTime finDelDia = hoy.atTime(23, 59, 59);

        List<User> todosLosUsuarios = userRepository.findByEnabled(true);

        List<User> usuariosQueMarcaron = asistenciaRepository
                .findUsuariosConAsistenciaEnFecha(inicioDelDia, finDelDia);

        List<User> usuariosSinMarcar = todosLosUsuarios.stream()
                .filter(user -> !usuariosQueMarcaron.contains(user))
                .toList();

        int faltasCreadas = 0;
        for (User user : usuariosSinMarcar) {
            try {
                Asistencia falta = new Asistencia(user, EstadoAsistencia.FALTA);
                asistenciaRepository.save(falta);
                faltasCreadas++;
            } catch (Exception e) {
                log.error("Error al registrar falta para usuario {}: {}", user.getId(), e.getMessage());
            }
        }
    }

    public List<Map<String, Object>> obtenerAsistenciasDelDia() {
        LocalDate hoy = LocalDate.now();
        LocalDateTime inicioDelDia = hoy.atStartOfDay();
        LocalDateTime finDelDia = hoy.atTime(23, 59, 59);

        List<Asistencia> asistencias = asistenciaRepository
                .findByHoraEntradaBetweenOrderByHoraEntradaAsc(inicioDelDia, finDelDia);

        return asistencias.stream()
                .map(asistencia -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("nombreUsuario", asistencia.getUser().getNombre());
                    item.put("email", asistencia.getUser().getEmail());
                    item.put("estado", asistencia.getEstado().getValue());
                    item.put("horaEntrada", asistencia.getHoraEntrada());
                    return item;
                })
                .toList();
    }

}
