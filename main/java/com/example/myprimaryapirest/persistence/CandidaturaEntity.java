package com.example.myprimaryapirest.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "candidaturas", uniqueConstraints = {
        @UniqueConstraint(name = "uk_candidatura_pessoa_vaga", columnNames = {"pessoa_id", "vaga_id"})
})
public class CandidaturaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pessoa_id", nullable = false)
    private PessoaEntity pessoa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vaga_id", nullable = false)
    private VagaEntity vaga;

    @Column(nullable = false)
    private Instant criadaEm;

    protected CandidaturaEntity() {
    }

    public CandidaturaEntity(PessoaEntity pessoa, VagaEntity vaga) {
        this.pessoa = pessoa;
        this.vaga = vaga;
        this.criadaEm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public PessoaEntity getPessoa() {
        return pessoa;
    }

    public VagaEntity getVaga() {
        return vaga;
    }

    public Instant getCriadaEm() {
        return criadaEm;
    }

    public void atualizar(PessoaEntity pessoa, VagaEntity vaga) {
        this.pessoa = pessoa;
        this.vaga = vaga;
    }
}
