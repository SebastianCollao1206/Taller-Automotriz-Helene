package com.pe.automotriz_helene_back.service;

import com.pe.automotriz_helene_back.dto.auth.AuthResponseDTO;
import com.pe.automotriz_helene_back.dto.auth.LoginRequestDTO;
import com.pe.automotriz_helene_back.model.User;
import com.pe.automotriz_helene_back.repository.RoleRepository;
import com.pe.automotriz_helene_back.repository.UserRepository;
import com.pe.automotriz_helene_back.security.CustomUserPrincipal;
import com.pe.automotriz_helene_back.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    @Transactional
    public AuthResponseDTO login(LoginRequestDTO loginRequest) {
        User user = userRepository.findByEmailAndEnabled(loginRequest.getEmail(), true)
                .orElseThrow(() -> {
                    User usuarioDeshabilitado = userRepository.findByEmail(loginRequest.getEmail())
                            .orElse(null);

                    if (usuarioDeshabilitado != null && !usuarioDeshabilitado.getEnabled()) {
                        throw new IllegalArgumentException("Tu cuenta está inactiva. Por favor, contacta con el gerente para activarla.");
                    }

                    throw new IllegalArgumentException("Credenciales inválidas");
                });

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getEmail());
        String jwtToken = jwtService.generateToken(userDetails);

        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        return new AuthResponseDTO(
                user.getId(),
                user.getNombre(),
                user.getEmail(),
                user.getImagenOriginal(),
                roles,
                jwtToken,
                "Inicio de sesión exitoso"
        );
    }

    @Transactional(readOnly = true)
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserPrincipal) {
            CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
            return userPrincipal.getUser();
        }
        throw new IllegalArgumentException("Usuario no autenticado");
    }

    public AuthResponseDTO logout() {
        SecurityContextHolder.clearContext();

        return new AuthResponseDTO(null, null, null, null, null, null,
                "Sesión cerrada exitosamente");
    }

}
