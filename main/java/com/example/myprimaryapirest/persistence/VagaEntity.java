package com.example.myprimaryapirest.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "vagas")
public class VagaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 160)
    private String titulo;

    @Column(nullable = false, length = 120)
    private String area;

    @Column(nullable = false, length = 40)
    private String senioridade;

    @Column(nullable = false)
    private boolean aceitaIniciante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private EmpresaEntity empresa;

    @OneToMany(mappedBy = "vaga")
    private List<CandidaturaEntity> candidaturas = new ArrayList<>();

    protected VagaEntity() {
    }

    public VagaEntity(
            String titulo, String area, String senioridade, boolean aceitaIniciante, EmpresaEntity empresa) {
        this.titulo = titulo;
        this.area = area;
        this.senioridade = senioridade;
        this.aceitaIniciante = aceitaIniciante;
        this.empresa = empresa;
    }

    public UUID getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getArea() {
        return area;
    }

    public String getSenioridade() {
        return senioridade;
    }

    public boolean isAceitaIniciante() {
        return aceitaIniciante;
    }

    public EmpresaEntity getEmpresa() {
        return empresa;
    }

    public void atualizar(
            String titulo, String area, String senioridade, boolean aceitaIniciante, EmpresaEntity empresa) {
        this.titulo = titulo;
        this.area = area;
        this.senioridade = senioridade;
        this.aceitaIniciante = aceitaIniciante;
        this.empresa = empresa;
    }
}
