package com.pe.automotriz_helene_back.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pe.automotriz_helene_back.exeption.FacialRecognitionException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class FacialEncodingService {

    @Value("${python.api.url}")
    private String pythonApiUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public byte[] obtenerEncodingFacial(MultipartFile imagen) {
        try {
            String imagenBase64 = convertirImagenABase64(imagen);

            Map<String, String> request = new HashMap<>();
            request.put("imagen", imagenBase64);

            String url = pythonApiUrl + "/api/codificar-imagen";
            log.info("URL Python API: {}", url);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(request, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            log.info("Respuesta de Python - Status: {}", response.getStatusCode());

            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> body = response.getBody();
                log.info("Body recibido: {}", body);

                if (body != null && Boolean.TRUE.equals(body.get("success"))) {
                    List<Double> encodingList = (List<Double>) body.get("encoding");
                    return serializarEncoding(encodingList);
                } else {
                    String mensaje = body != null ? (String) body.get("mensaje") : "Error desconocido";
                    throw new FacialRecognitionException(mensaje);
                }
            } else {
                throw new FacialRecognitionException("Error al comunicarse con API Python");
            }

        } catch (HttpClientErrorException e) {
            // Capturar errores 4xx de la API Python
            log.error("Error HTTP al procesar la imagen: {}", e.getStatusCode());
            try {
                Map<String, Object> errorBody = new ObjectMapper().readValue(
                        e.getResponseBodyAsString(),
                        Map.class
                );
                String mensaje = (String) errorBody.get("mensaje");
                throw new FacialRecognitionException(mensaje != null ? mensaje : "No se pudo procesar la imagen");
            } catch (Exception parseEx) {
                throw new FacialRecognitionException("No se pudo procesar la imagen facial");
            }
        } catch (IOException e) {
            log.error("Error de E/S al procesar la imagen", e);
            throw new FacialRecognitionException("No se pudo leer la imagen");
        } catch (FacialRecognitionException e) {
            throw e; // Re-lanzar excepciones de reconocimiento facial
        } catch (Exception e) {
            log.error("Error inesperado al procesar el encoding facial", e);
            throw new FacialRecognitionException("Error inesperado al procesar el reconocimiento facial");
        }
    }

    private String convertirImagenABase64(MultipartFile imagen) throws IOException {
        byte[] bytes = imagen.getBytes();
        String base64 = Base64.getEncoder().encodeToString(bytes);
        String contentType = imagen.getContentType();
        return "data:" + contentType + ";base64," + base64;
    }

    private byte[] serializarEncoding(List<Double> encodingList) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        String jsonEncoding = mapper.writeValueAsString(encodingList);
        return jsonEncoding.getBytes(StandardCharsets.UTF_8);
    }

}
