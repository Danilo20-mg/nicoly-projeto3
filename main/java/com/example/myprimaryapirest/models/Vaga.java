package com.example.myprimaryapirest.models;

public record Vaga(
        String id,
        String titulo,
        String area,
        String senioridade,
        boolean aceitaIniciante,
        String empresaSlug
) {
    public Vaga(String id, String titulo, String area, String senioridade, boolean aceitaIniciante) {
        this(id, titulo, area, senioridade, aceitaIniciante, null);
    }
}