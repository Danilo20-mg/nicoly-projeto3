package com.example.myprimaryapirest.repository;

import com.example.myprimaryapirest.persistence.EmpresaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EmpresaRepository extends JpaRepository<EmpresaEntity, UUID> {
    Optional<EmpresaEntity> findBySlug(String slug);
    boolean existsBySlug(String slug);
}
