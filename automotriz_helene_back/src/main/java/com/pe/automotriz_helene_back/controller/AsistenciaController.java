package com.pe.automotriz_helene_back.controller;

import com.pe.automotriz_helene_back.dto.asistencia.AsistenciaResponseDTO;
import com.pe.automotriz_helene_back.model.Asistencia;
import com.pe.automotriz_helene_back.service.AsistenciaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/asistencia")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class AsistenciaController {

    private final AsistenciaService asistenciaService;

    @GetMapping("/del-dia")
    public ResponseEntity<?> obtenerAsistenciasDelDia() {
        try {
            List<Map<String, Object>> asistencias = asistenciaService.obtenerAsistenciasDelDia();
            return ResponseEntity.ok()
                    .body(Map.of(
                            "success", true,
                            "total", asistencias.size(),
                            "asistencias", asistencias
                    ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "mensaje", e.getMessage()));
        }
    }

    @PostMapping("/reconocer")
    public ResponseEntity<?> reconocerRostro(@RequestBody Map<String, String> request) {
        try {
            String imagen = request.get("imagen");

            if (imagen == null || imagen.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "mensaje", "Imagen es requerida"));
            }

            Map<String, Object> resultado = asistenciaService.reconocerUsuario(imagen);

            if (Boolean.TRUE.equals(resultado.get("success"))) {
                Map<String, Object> usuario = (Map<String, Object>) resultado.get("usuario");

                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("userId", ((Number) usuario.get("id")).longValue());
                response.put("nombre", usuario.get("nombre"));
                response.put("email", usuario.get("email"));
                response.put("confianza", resultado.get("confianza"));
                response.put("mensaje", resultado.get("mensaje"));

                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("success", false, "mensaje", resultado.get("mensaje")));
            }

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "mensaje", e.getMessage()));
        }
    }

    @PostMapping("/verificar-parpadeo")
    public ResponseEntity<?> verificarParpadeo(@RequestBody Map<String, String> request) {
        try {
            String imagen = request.get("imagen");

            if (imagen == null || imagen.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "mensaje", "Imagen es requerida"));
            }

            Map<String, Object> resultado = asistenciaService.verificarParpadeo(imagen);

            return ResponseEntity.ok(resultado);

        } catch (Exception e) {
            log.error("Error verificando parpadeo: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "mensaje", e.getMessage()));
        }
    }

    @PostMapping("/registrar")
    public ResponseEntity<?> registrarAsistencia(@RequestBody Map<String, Long> request) {
        try {
            Long userId = request.get("userId");

            if (userId == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "mensaje", "userId es requerido"));
            }

            Asistencia asistencia = asistenciaService.registrarAsistencia(userId);
            AsistenciaResponseDTO response = new AsistenciaResponseDTO(asistencia);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("success", true, "asistencia", response));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "mensaje", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "mensaje", "Error interno del servidor"));
        }
    }

    @PostMapping("/reiniciar-parpadeos")
    public ResponseEntity<?> reiniciarParpadeos() {
        try {
            asistenciaService.reiniciarParpadeos();
            return ResponseEntity.ok(Map.of("success", true, "mensaje", "Contador reiniciado"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", true, "mensaje", "Reiniciado localmente"));
        }
    }

}
