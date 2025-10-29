package com.pe.automotriz_helene_back.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Slf4j
public class FileController {
    @Value("${upload.path}")
    private String UPLOAD_DIR;

    @GetMapping("/images/**")
    public ResponseEntity<Resource> obtenerImagen(HttpServletRequest request) {
        try {
            String fullPath = request.getRequestURI().substring(
                    request.getRequestURI().indexOf("/images/") + "/images/".length()
            );

            Path rutaArchivo = Paths.get(UPLOAD_DIR).resolve(fullPath).normalize();
            Resource resource = new UrlResource(rutaArchivo.toUri());

            if (resource.exists() && resource.isReadable()) {
                String contentType = Files.probeContentType(rutaArchivo);
                if (contentType == null) {
                    contentType = "application/octet-stream";
                }

                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "inline; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            } else {
                log.warn("Imagen no encontrada: {}", fullPath);
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            log.error("Error al obtener imagen", e);
            return ResponseEntity.notFound().build();
        }
    }

}
