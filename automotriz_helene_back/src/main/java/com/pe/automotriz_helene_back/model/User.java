package com.pe.automotriz_helene_back.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "usuario")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(unique = true, nullable = false, length = 100)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true, length = 8)
    private String dni;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Lob
    @Column(name = "codificacion_facial", columnDefinition = "LONGBLOB")
    private byte[] codificacionFacial;

    @Column(name = "imagen_original", length = 500)
    private String imagenOriginal;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "usuario_rol",
            joinColumns = @JoinColumn(name = "id_usuario"),
            inverseJoinColumns = @JoinColumn(name = "id_rol")
    )
    private Set<Role> roles = new HashSet<>();

    public User(String nombre, String password, String email, String dni, String imagenOriginal, Set<Role> roles){

        if (roles == null || roles.isEmpty()){
            throw new IllegalArgumentException("El usuario debe de tener un rol");
        }

        if (imagenOriginal == null || imagenOriginal.trim().isEmpty()){
            throw new IllegalArgumentException("La imagen es obligatoria");
        }

        this.nombre = nombre;
        this.email = email;
        this.password = password;
        this.dni = dni;
        this.imagenOriginal = imagenOriginal;
        this.enabled = true;
        this.roles = new HashSet<>(roles);
    }

    @PrePersist
    protected void onCreated(){
        if (fechaCreacion == null){
            fechaCreacion = LocalDateTime.now();
        }
    }

    public void addRole(Role role){
        this.roles.add(role);
    }

    public void removeRole(Role role) {
        if (this.roles != null) {
            this.roles.remove(role);
        }
    }

    public boolean hasRole(String roleName){
        return roles.stream()
                .anyMatch(role -> role.getName().name().equals(roleName));
    }

}
