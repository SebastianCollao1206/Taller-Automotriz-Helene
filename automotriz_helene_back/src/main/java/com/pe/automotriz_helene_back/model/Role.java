package com.pe.automotriz_helene_back.model;

import com.pe.automotriz_helene_back.model.enun.RoleName;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "rol")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "nombre",nullable = false, unique = true, length = 50)
    private RoleName name;

    @Column(nullable = false)
    private Boolean enabled = true;

    public Role(RoleName name) {
        this.name = name;
        this.enabled = true;
    }

}
