package com.example.myprimaryapirest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CandidaturaLoteRequest(@NotEmpty List<@Valid CandidaturaRequest> candidaturas) {
}
