package com.example.myprimaryapirest.models;

import java.time.Instant;

public record Candidatura(
        String id,
        String pessoaId,
        String vagaId,
        Instant criadaEm
) {
}
