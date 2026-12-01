package com.example.myprimaryapirest.service;

import com.example.myprimaryapirest.models.Estatisticas;
import com.example.myprimaryapirest.repository.VagaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class EstatisticasService {

    private final VagaRepository repository;

    public EstatisticasService(VagaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Estatisticas calcular() {
        return new Estatisticas(
                repository.count(),
                repository.countByAceitaInicianteTrue(),
                contagem(repository.contarPorArea()),
                contagem(repository.contarPorSenioridade())
        );
    }

    private Map<String, Long> contagem(Iterable<Object[]> resultado) {
        Map<String, Long> valores = new LinkedHashMap<>();
        for (Object[] linha : resultado) {
            valores.put((String) linha[0], (Long) linha[1]);
        }
        return valores;
    }
}
