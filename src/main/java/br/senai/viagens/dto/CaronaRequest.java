package br.senai.viagens.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CaronaRequest(
        @NotNull(message="idFuncionario é obrigatório")
        @Positive(message="idFuncionario deve ser positivo")
        Integer idFuncionario
) { }
