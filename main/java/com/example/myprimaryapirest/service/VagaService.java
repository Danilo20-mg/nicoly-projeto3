package com.example.myprimaryapirest.service;

import com.example.myprimaryapirest.dto.VagaRequest;
import com.example.myprimaryapirest.exception.ResourceNotFoundException;
import com.example.myprimaryapirest.models.PaginaResponse;
import com.example.myprimaryapirest.models.Vaga;
import com.example.myprimaryapirest.persistence.EmpresaEntity;
import com.example.myprimaryapirest.persistence.VagaEntity;
import com.example.myprimaryapirest.repository.EmpresaRepository;
import com.example.myprimaryapirest.repository.VagaRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class VagaService {

    private final VagaRepository repository;
    private final EmpresaRepository empresaRepository;

    public VagaService(VagaRepository repository, EmpresaRepository empresaRepository) {
        this.repository = repository;
        this.empresaRepository = empresaRepository;
    }

    @Transactional(readOnly = true)
    public PaginaResponse<Vaga> listar(
            int page, int size, String busca, String area, String senioridade, Boolean aceitaIniciante) {
        if (page < 0 || size < 1 || size > 100) {
            throw new com.example.myprimaryapirest.exception.InvalidRequestException(
                    "A página deve ser maior ou igual a zero e o tamanho deve estar entre 1 e 100."
            );
        }
        PageRequest pageable = PageRequest.of(page, size, Sort.by("titulo").ascending());
        Page<VagaEntity> result = repository.findAll((root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (busca != null && !busca.isBlank()) {
                String termo = "%" + busca.trim().toLowerCase() + "%";
                predicates.add(builder.or(
                        builder.like(builder.lower(root.get("titulo")), termo),
                        builder.like(builder.lower(root.get("area")), termo),
                        builder.like(builder.lower(root.get("senioridade")), termo),
                        builder.like(builder.lower(root.join("empresa").get("nome")), termo),
                        builder.like(builder.lower(root.join("empresa").get("slug")), termo)
                ));
            }
            if (area != null && !area.isBlank()) {
                predicates.add(builder.equal(builder.lower(root.get("area")), area.trim().toLowerCase()));
            }
            if (senioridade != null && !senioridade.isBlank()) {
                predicates.add(builder.equal(
                        builder.lower(root.get("senioridade")), senioridade.trim().toLowerCase()
                ));
            }
            if (aceitaIniciante != null) {
                predicates.add(builder.equal(root.get("aceitaIniciante"), aceitaIniciante));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        }, pageable);
        return new PaginaResponse<>(
                result.getContent().stream().map(VagaService::toModel).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public Vaga buscarPorId(String id) {
        return toModel(obterEntidade(id));
    }

    @Transactional
    public Vaga criar(VagaRequest request) {
        EmpresaEntity empresa = obterEmpresa(request.empresaSlug());
        return toModel(repository.saveAndFlush(new VagaEntity(
                request.titulo(), request.area(), request.senioridade(),
                request.aceitaIniciante(), empresa
        )));
    }

    @Transactional
    public Vaga atualizar(String id, VagaRequest request) {
        VagaEntity vaga = obterEntidade(id);
        EmpresaEntity empresa = obterEmpresa(request.empresaSlug());
        vaga.atualizar(
                request.titulo(), request.area(), request.senioridade(),
                request.aceitaIniciante(), empresa
        );
        return toModel(repository.saveAndFlush(vaga));
    }

    @Transactional
    public void excluir(String id) {
        repository.delete(obterEntidade(id));
        repository.flush();
    }

    private VagaEntity obterEntidade(String id) {
        UUID uuid = IdentifierParser.parse(id);
        return repository.findById(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Vaga não encontrada."));
    }

    private EmpresaEntity obterEmpresa(String slug) {
        return empresaRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Empresa da vaga não encontrada."));
    }

    private static Vaga toModel(VagaEntity entity) {
        return new Vaga(
                entity.getId().toString(),
                entity.getTitulo(),
                entity.getArea(),
                entity.getSenioridade(),
                entity.isAceitaIniciante(),
                entity.getEmpresa().getSlug()
        );
    }
}
