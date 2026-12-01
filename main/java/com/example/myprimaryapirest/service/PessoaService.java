package com.example.myprimaryapirest.service;

import com.example.myprimaryapirest.dto.PessoaRequest;
import com.example.myprimaryapirest.exception.DuplicateResourceException;
import com.example.myprimaryapirest.exception.ResourceNotFoundException;
import com.example.myprimaryapirest.models.Pessoa;
import com.example.myprimaryapirest.persistence.PessoaEntity;
import com.example.myprimaryapirest.repository.PessoaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class PessoaService {

    private final PessoaRepository repository;

    public PessoaService(PessoaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Pessoa> listar() {
        return repository.findAll().stream().map(PessoaService::toModel).toList();
    }

    @Transactional(readOnly = true)
    public Pessoa buscarPorId(String id) {
        return toModel(obterEntidade(id));
    }

    @Transactional
    public Pessoa criar(PessoaRequest request) {
        if (repository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateResourceException("Já existe uma pessoa com esse e-mail.");
        }
        return toModel(repository.saveAndFlush(new PessoaEntity(
                request.nome(), request.email(), request.area(), request.senioridade()
        )));
    }

    @Transactional
    public Pessoa atualizar(String id, PessoaRequest request) {
        PessoaEntity pessoa = obterEntidade(id);
        repository.findByEmailIgnoreCase(request.email())
                .filter(outra -> !outra.getId().equals(pessoa.getId()))
                .ifPresent(outra -> {
                    throw new DuplicateResourceException("Já existe uma pessoa com esse e-mail.");
                });
        pessoa.atualizar(request.nome(), request.email(), request.area(), request.senioridade());
        return toModel(repository.saveAndFlush(pessoa));
    }

    @Transactional
    public void excluir(String id) {
        repository.delete(obterEntidade(id));
        repository.flush();
    }

    private PessoaEntity obterEntidade(String id) {
        UUID uuid = IdentifierParser.parse(id);
        return repository.findById(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa não encontrada."));
    }

    private static Pessoa toModel(PessoaEntity entity) {
        return new Pessoa(
                entity.getId().toString(),
                entity.getNome(),
                entity.getEmail(),
                entity.getArea(),
                entity.getSenioridade()
        );
    }
}
