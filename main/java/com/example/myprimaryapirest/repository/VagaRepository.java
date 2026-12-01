package com.example.myprimaryapirest.repository;

import com.example.myprimaryapirest.persistence.VagaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface VagaRepository extends JpaRepository<VagaEntity, UUID>, JpaSpecificationExecutor<VagaEntity> {
    long countByAceitaInicianteTrue();

    @Query("select v.area, count(v) from VagaEntity v group by v.area")
    List<Object[]> contarPorArea();

    @Query("select v.senioridade, count(v) from VagaEntity v group by v.senioridade")
    List<Object[]> contarPorSenioridade();
}
