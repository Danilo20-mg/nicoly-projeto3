package com.example.myprimaryapirest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VagaRequest(
        @NotBlank @Size(max = 160) String titulo,
        @NotBlank @Size(max = 120) String area,
        @NotBlank @Size(max = 40) String senioridade,
        @NotNull Boolean aceitaIniciante,
        @NotBlank @Size(max = 80) String empresaSlug
) {
    public VagaRequest(String titulo, String area, String senioridade, Boolean aceitaIniciante) {
        this(titulo, area, senioridade, aceitaIniciante, null);
    }
}
