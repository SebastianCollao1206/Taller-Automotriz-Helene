package com.pe.automotriz_helene_back.controller;

import com.pe.automotriz_helene_back.dto.user.ActualizarUserDTO;
import com.pe.automotriz_helene_back.dto.user.CrearUserDTO;
import com.pe.automotriz_helene_back.dto.user.UserResponseDTO;
import com.pe.automotriz_helene_back.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> listarTodos() {
        List<UserResponseDTO> users = userService.listarTodos();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> buscarPorId(@PathVariable Long id) {
        try {
            UserResponseDTO user = userService.buscarPorId(id);
            return ResponseEntity.ok(user);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping(path = "/crear", consumes = {"multipart/form-data"})
    public ResponseEntity<UserResponseDTO> crearUsuario(
            @RequestPart("usuario") @Valid CrearUserDTO dto,
            @RequestPart("imagen") MultipartFile imagen
    ) {
        if (imagen == null || imagen.isEmpty()) {
            throw new IllegalArgumentException("La imagen es obligatoria");
        }

        if (!imagen.getContentType().startsWith("image/")) {
            throw new IllegalArgumentException("El archivo debe ser una imagen");
        }

        UserResponseDTO usuario = userService.crearUsuario(dto, imagen);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuario);
    }

    @PatchMapping(path = "/actualizar/{id}", consumes = {"multipart/form-data"})
    public ResponseEntity<UserResponseDTO> actualizarUsuario(
            @PathVariable Long id,
            @RequestPart("usuario") @Valid ActualizarUserDTO dto,
            @RequestPart(value = "imagen", required = false) MultipartFile imagen
    ) {
        if (imagen != null && !imagen.isEmpty() && !imagen.getContentType().startsWith("image/")) {
            throw new IllegalArgumentException("El archivo debe ser una imagen");
        }

        UserResponseDTO usuario = userService.actualizarUsuario(id, dto, imagen);
        return ResponseEntity.ok(usuario);
    }

    @PatchMapping("/cambiar-estado/{id}")
    public ResponseEntity<UserResponseDTO> cambiarEstado(
            @PathVariable Long id,
            @RequestParam Boolean enabled
    ) {
        UserResponseDTO usuario = userService.cambiarEstado(id, enabled);
        return ResponseEntity.ok(usuario);
    }

}
