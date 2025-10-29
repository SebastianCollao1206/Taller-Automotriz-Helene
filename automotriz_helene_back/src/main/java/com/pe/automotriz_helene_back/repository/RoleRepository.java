package com.pe.automotriz_helene_back.repository;

import com.pe.automotriz_helene_back.model.Role;
import com.pe.automotriz_helene_back.model.enun.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
    Optional<Role> findByNameAndEnabled(RoleName name, Boolean enabled);

}
