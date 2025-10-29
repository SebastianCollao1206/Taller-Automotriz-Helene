package com.pe.automotriz_helene_back.service;

import com.pe.automotriz_helene_back.dto.user.ActualizarUserDTO;
import com.pe.automotriz_helene_back.dto.user.CrearUserDTO;
import com.pe.automotriz_helene_back.dto.user.UserResponseDTO;
import com.pe.automotriz_helene_back.model.Role;
import com.pe.automotriz_helene_back.model.User;
import com.pe.automotriz_helene_back.repository.RoleRepository;
import com.pe.automotriz_helene_back.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final FacialEncodingService facialEncodingService;

    @Value("${upload.path}")
    private String UPLOAD_DIR;

    @Transactional(readOnly = true)
    public List<UserResponseDTO> listarTodos() {
        return userRepository.findAll().stream()
                .map(UserResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserResponseDTO buscarPorId(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        return new UserResponseDTO(user);
    }

    @Transactional
    public UserResponseDTO crearUsuario(CrearUserDTO dto, MultipartFile imagen) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("El email ya está registrado");
        }
        if (userRepository.existsByDni(dto.getDni())) {
            throw new IllegalArgumentException("El DNI ya está registrado");
        }
        if (imagen == null || imagen.isEmpty()) {
            throw new IllegalArgumentException("La imagen es obligatoria");
        }

        Set<Role> roles = validarYObtenerRoles(dto.getRoleIds());
        byte[] encodingFacial = facialEncodingService.obtenerEncodingFacial(imagen);
        String rutaImagen = guardarImagen(imagen);

        User usuario = new User(
                dto.getNombre(),
                passwordEncoder.encode(dto.getPassword()),
                dto.getEmail(),
                dto.getDni(),
                rutaImagen,
                roles
        );
        usuario.setCodificacionFacial(encodingFacial);

        User usuarioGuardado = userRepository.save(usuario);
        return new UserResponseDTO(usuarioGuardado);
    }

    @Transactional
    public UserResponseDTO actualizarUsuario(Long id, ActualizarUserDTO dto, MultipartFile imagen) {
        User usuario = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        if (dto.getEmail() != null && !dto.getEmail().trim().isEmpty()) {
            String emailNuevo = dto.getEmail().trim();
            if (!usuario.getEmail().equals(emailNuevo) && userRepository.existsByEmail(emailNuevo)) {
                throw new IllegalArgumentException("El email ya está en uso");
            }
            usuario.setEmail(emailNuevo);
        }

        if (dto.getPassword() != null && !dto.getPassword().trim().isEmpty()) {
            usuario.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            Set<Role> rolesNuevos = validarYObtenerRoles(dto.getRoleIds());
            usuario.setRoles(rolesNuevos);
        }

        if (dto.getEnabled() != null) {
            usuario.setEnabled(dto.getEnabled());
        }

        if (imagen != null && !imagen.isEmpty()) {
            byte[] encodingFacial = facialEncodingService.obtenerEncodingFacial(imagen);

            String rutaImagenNueva = guardarImagen(imagen);

            if (usuario.getImagenOriginal() != null) {
                eliminarArchivo(usuario.getImagenOriginal());
            }

            usuario.setImagenOriginal(rutaImagenNueva);
            usuario.setCodificacionFacial(encodingFacial);
        }

        User usuarioActualizado = userRepository.save(usuario);
        return new UserResponseDTO(usuarioActualizado);
    }

    @Transactional
    public UserResponseDTO cambiarEstado(Long id, Boolean enabled) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        user.setEnabled(enabled);
        User usuarioActualizado = userRepository.save(user);

        return new UserResponseDTO(usuarioActualizado);
    }

    /*METODOS AUXILIARES*/
    private Set<Role> validarYObtenerRoles(Set<Long> roleIds) {
        Set<Role> roles = new HashSet<>();
        for (Long roleId : roleIds) {
            Role role = roleRepository.findById(roleId)
                    .orElseThrow(() -> new IllegalArgumentException("Rol no encontrado: " + roleId));

            if (!role.getEnabled()) {
                throw new IllegalArgumentException("El rol con ID " + roleId + " no está activo");
            }
            roles.add(role);
        }
        return roles;
    }

    private String guardarImagen(MultipartFile file) {
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists() && !uploadDir.mkdirs()) {
            throw new RuntimeException("No se pudo crear el directorio de uploads");
        }

        String extension = getExtension(file.getOriginalFilename());
        String nombreArchivo = UUID.randomUUID().toString() + extension;
        Path rutaCompleta = Paths.get(UPLOAD_DIR, nombreArchivo);

        try {
            Files.write(rutaCompleta, file.getBytes());
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar la imagen: " + e.getMessage());
        }

        return nombreArchivo;
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return ".jpg";
        }
        return filename.substring(filename.lastIndexOf("."));
    }

    private void eliminarArchivo(String nombreArchivo) {
        try {
            Path ruta = Paths.get(UPLOAD_DIR, nombreArchivo);
            Files.deleteIfExists(ruta);
        } catch (Exception e) {
        }
    }

}
