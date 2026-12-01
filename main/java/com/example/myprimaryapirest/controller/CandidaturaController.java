package com.example.myprimaryapirest.controller;

import com.example.myprimaryapirest.dto.CandidaturaLoteRequest;
import com.example.myprimaryapirest.dto.CandidaturaRequest;
import com.example.myprimaryapirest.models.Candidatura;
import com.example.myprimaryapirest.service.CandidaturaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/candidaturas")
public class CandidaturaController {

    private final CandidaturaService service;

    public CandidaturaController(CandidaturaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Candidatura> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Candidatura buscarPorId(@PathVariable String id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<Candidatura> criar(@Valid @RequestBody CandidaturaRequest request) {
        Candidatura candidatura = service.criar(request);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(candidatura.id())
                .toUri()).body(candidatura);
    }

    @PostMapping("/lote")
    public ResponseEntity<List<Candidatura>> criarLote(@Valid @RequestBody CandidaturaLoteRequest request) {
        List<Candidatura> candidaturas = service.criarLote(request.candidaturas());
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().build().toUri())
                .body(candidaturas);
    }

    @PutMapping("/{id}")
    public Candidatura atualizar(@PathVariable String id, @Valid @RequestBody CandidaturaRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable String id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
