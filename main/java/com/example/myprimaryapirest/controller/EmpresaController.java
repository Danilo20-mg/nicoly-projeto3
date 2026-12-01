
package com.example.myprimaryapirest.controller;

import com.example.myprimaryapirest.models.Empresa;
import com.example.myprimaryapirest.dto.EmpresaRequest;
import com.example.myprimaryapirest.service.EmpresaService;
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
@RequestMapping("/empresas")
public class EmpresaController {

    private final EmpresaService service;

    public EmpresaController(EmpresaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Empresa> obterTodas() {
        return service.listar();
    }

    @GetMapping("/{slug}")
    public Empresa obterPorSlug(@PathVariable String slug) {
        return service.buscarPorSlug(slug);
    }

    @PostMapping
    public ResponseEntity<Empresa> criar(@Valid @RequestBody EmpresaRequest request) {
        Empresa empresa = service.criar(request);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{slug}")
                .buildAndExpand(empresa.slug())
                .toUri()).body(empresa);
    }

    @PutMapping("/{slug}")
    public Empresa atualizar(@PathVariable String slug, @Valid @RequestBody EmpresaRequest request) {
        return service.atualizar(slug, request);
    }

    @DeleteMapping("/{slug}")
    public ResponseEntity<Void> excluir(@PathVariable String slug) {
        service.excluir(slug);
        return ResponseEntity.noContent().build();
    }
}
