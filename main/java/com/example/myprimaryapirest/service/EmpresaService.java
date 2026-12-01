package com.example.myprimaryapirest.service;

import com.example.myprimaryapirest.dto.EmpresaRequest;
import com.example.myprimaryapirest.exception.DuplicateResourceException;
import com.example.myprimaryapirest.exception.ResourceNotFoundException;
import com.example.myprimaryapirest.models.Empresa;
import com.example.myprimaryapirest.persistence.EmpresaEntity;
import com.example.myprimaryapirest.repository.EmpresaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmpresaService {

    private final EmpresaRepository repository;

    public EmpresaService(EmpresaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Empresa> listar() {
        return repository.findAll().stream().map(EmpresaService::toModel).toList();
    }

    @Transactional(readOnly = true)
    public Empresa buscarPorSlug(String slug) {
        return toModel(obterEntidade(slug));
    }

    @Transactional
    public Empresa criar(EmpresaRequest request) {
        if (repository.existsBySlug(request.slug())) {
            throw new DuplicateResourceException("Já existe uma empresa com esse slug.");
        }
        return toModel(repository.saveAndFlush(new EmpresaEntity(
                request.nome(), request.slug(), request.site(), request.descricao()
        )));
    }

    @Transactional
    public Empresa atualizar(String slug, EmpresaRequest request) {
        EmpresaEntity empresa = obterEntidade(slug);
        if (!slug.equals(request.slug()) && repository.existsBySlug(request.slug())) {
            throw new DuplicateResourceException("Já existe uma empresa com esse slug.");
        }
        empresa.atualizar(request.nome(), request.slug(), request.site(), request.descricao());
        return toModel(repository.saveAndFlush(empresa));
    }

    @Transactional
    public void excluir(String slug) {
        repository.delete(obterEntidade(slug));
        repository.flush();
    }

    private EmpresaEntity obterEntidade(String slug) {
        return repository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Empresa não encontrada."));
    }

    private static Empresa toModel(EmpresaEntity entity) {
        return new Empresa(
                entity.getId().toString(),
                entity.getNome(),
                entity.getSlug(),
                entity.getSite(),
                entity.getDescricao()
        );
    }
}
