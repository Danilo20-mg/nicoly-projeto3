package com.example.myprimaryapirest.repository;

import com.example.myprimaryapirest.persistence.CandidaturaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CandidaturaRepository extends JpaRepository<CandidaturaEntity, UUID> {
    boolean existsByPessoa_IdAndVaga_Id(UUID pessoaId, UUID vagaId);
}
