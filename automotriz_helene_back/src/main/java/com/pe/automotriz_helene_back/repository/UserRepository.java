package com.pe.automotriz_helene_back.repository;

import com.pe.automotriz_helene_back.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User>findByEmailAndEnabled(String email, Boolean enabled);
    boolean existsByEmail (String email);
    boolean existsByDni (String dni);
    List<User> findByEnabled (Boolean enabled);
    Optional<User> findByEmail(String email);
    Optional<User> findByDni(String dni);

}
