package br.senai.viagens.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UnidadeRequest(
        @NotBlank(message = "cidade é obrigatória")
        @Size(max = 100, message = "cidade deve ter no máximo 100 caracteres")
        String cidade,

        @NotBlank(message = "uf é obrigatória")
        @Pattern(regexp = "[A-Za-z]{2}", message = "uf deve conter exatamente 2 letras")
        String uf
) { }
