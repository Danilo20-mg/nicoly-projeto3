package com.example.myprimaryapirest.service;

import com.example.myprimaryapirest.dto.CandidaturaRequest;
import com.example.myprimaryapirest.exception.DuplicateResourceException;
import com.example.myprimaryapirest.exception.ResourceNotFoundException;
import com.example.myprimaryapirest.models.Candidatura;
import com.example.myprimaryapirest.persistence.CandidaturaEntity;
import com.example.myprimaryapirest.persistence.PessoaEntity;
import com.example.myprimaryapirest.persistence.VagaEntity;
import com.example.myprimaryapirest.repository.CandidaturaRepository;
import com.example.myprimaryapirest.repository.PessoaRepository;
import com.example.myprimaryapirest.repository.VagaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class CandidaturaService {

    private final CandidaturaRepository repository;
    private final PessoaRepository pessoaRepository;
    private final VagaRepository vagaRepository;

    public CandidaturaService(
            CandidaturaRepository repository,
            PessoaRepository pessoaRepository,
            VagaRepository vagaRepository) {
        this.repository = repository;
        this.pessoaRepository = pessoaRepository;
        this.vagaRepository = vagaRepository;
    }

    @Transactional(readOnly = true)
    public List<Candidatura> listar() {
        return repository.findAll().stream().map(CandidaturaService::toModel).toList();
    }

    @Transactional(readOnly = true)
    public Candidatura buscarPorId(String id) {
        return toModel(obterEntidade(id));
    }

    @Transactional
    public Candidatura criar(CandidaturaRequest request) {
        PessoaEntity pessoa = obterPessoa(request.pessoaId());
        VagaEntity vaga = obterVaga(request.vagaId());
        validarNovaCandidatura(pessoa.getId(), vaga.getId());
        return toModel(repository.saveAndFlush(new CandidaturaEntity(pessoa, vaga)));
    }

    @Transactional
    public List<Candidatura> criarLote(List<CandidaturaRequest> requests) {
        List<PessoaEntity> pessoas = new ArrayList<>(requests.size());
        List<VagaEntity> vagas = new ArrayList<>(requests.size());
        Set<String> combinacoes = new HashSet<>();

        for (CandidaturaRequest request : requests) {
            UUID pessoaId = IdentifierParser.parse(request.pessoaId());
            UUID vagaId = IdentifierParser.parse(request.vagaId());
            PessoaEntity pessoa = pessoaRepository.findById(pessoaId)
                    .orElseThrow(() -> new ResourceNotFoundException("Pessoa da candidatura não encontrada."));
            VagaEntity vaga = vagaRepository.findById(vagaId)
                    .orElseThrow(() -> new ResourceNotFoundException("Vaga da candidatura não encontrada."));
            String combinacao = pessoaId + ":" + vagaId;
            if (!combinacoes.add(combinacao) || repository.existsByPessoa_IdAndVaga_Id(pessoaId, vagaId)) {
                throw new DuplicateResourceException("Já existe candidatura dessa pessoa para essa vaga.");
            }
            pessoas.add(pessoa);
            vagas.add(vaga);
        }

        List<CandidaturaEntity> novas = new ArrayList<>(requests.size());
        for (int index = 0; index < requests.size(); index++) {
            novas.add(new CandidaturaEntity(pessoas.get(index), vagas.get(index)));
        }
        return repository.saveAllAndFlush(novas).stream().map(CandidaturaService::toModel).toList();
    }

    @Transactional
    public Candidatura atualizar(String id, CandidaturaRequest request) {
        CandidaturaEntity candidatura = obterEntidade(id);
        PessoaEntity pessoa = obterPessoa(request.pessoaId());
        VagaEntity vaga = obterVaga(request.vagaId());
        if ((!candidatura.getPessoa().getId().equals(pessoa.getId())
                || !candidatura.getVaga().getId().equals(vaga.getId()))
                && repository.existsByPessoa_IdAndVaga_Id(pessoa.getId(), vaga.getId())) {
            throw new DuplicateResourceException("Já existe candidatura dessa pessoa para essa vaga.");
        }
        candidatura.atualizar(pessoa, vaga);
        return toModel(repository.saveAndFlush(candidatura));
    }

    @Transactional
    public void excluir(String id) {
        repository.delete(obterEntidade(id));
        repository.flush();
    }

    private void validarNovaCandidatura(UUID pessoaId, UUID vagaId) {
        if (repository.existsByPessoa_IdAndVaga_Id(pessoaId, vagaId)) {
            throw new DuplicateResourceException("Já existe candidatura dessa pessoa para essa vaga.");
        }
    }

    private CandidaturaEntity obterEntidade(String id) {
        return repository.findById(IdentifierParser.parse(id))
                .orElseThrow(() -> new ResourceNotFoundException("Candidatura não encontrada."));
    }

    private PessoaEntity obterPessoa(String id) {
        return pessoaRepository.findById(IdentifierParser.parse(id))
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa da candidatura não encontrada."));
    }

    private VagaEntity obterVaga(String id) {
        return vagaRepository.findById(IdentifierParser.parse(id))
                .orElseThrow(() -> new ResourceNotFoundException("Vaga da candidatura não encontrada."));
    }

    private static Candidatura toModel(CandidaturaEntity entity) {
        return new Candidatura(
                entity.getId().toString(),
                entity.getPessoa().getId().toString(),
                entity.getVaga().getId().toString(),
                entity.getCriadaEm()
        );
    }
}
