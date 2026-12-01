package com.example.myprimaryapirest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EmpresaRequest(
        @NotBlank @Size(max = 120) String nome,
        @NotBlank @Size(max = 80) @Pattern(regexp = "[a-z0-9]+(?:-[a-z0-9]+)*") String slug,
        @NotBlank @Size(max = 2048) @Pattern(regexp = "https?://.+", message = "deve ser uma URL HTTP ou HTTPS") String site,
        @NotBlank @Size(max = 2000) String descricao
) {
}
