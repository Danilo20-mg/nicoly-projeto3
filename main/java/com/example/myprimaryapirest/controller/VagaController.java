package com.example.myprimaryapirest.controller;

import com.example.myprimaryapirest.models.Vaga;
import com.example.myprimaryapirest.models.PaginaResponse;
import com.example.myprimaryapirest.dto.VagaRequest;
import com.example.myprimaryapirest.service.VagaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/vagas")
public class VagaController {

    private final VagaService service;

    public VagaController(VagaService service) {
        this.service = service;
    }

    @GetMapping
    public PaginaResponse<Vaga> obterTodas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) String area,
            @RequestParam(required = false) String senioridade,
            @RequestParam(required = false) Boolean aceitaIniciante) {
        return service.listar(page, size, busca, area, senioridade, aceitaIniciante);
    }

    @GetMapping("/{id}")
    public Vaga obterPorId(@PathVariable String id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<Vaga> criar(@Valid @RequestBody VagaRequest request) {
        Vaga vaga = service.criar(request);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(vaga.id())
                .toUri()).body(vaga);
    }

    @PutMapping("/{id}")
    public Vaga atualizar(@PathVariable String id, @Valid @RequestBody VagaRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable String id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}