package br.senai.viagens.dto;

import br.senai.viagens.model.Combustivel;
import jakarta.validation.constraints.*;

public record CarroRequest(
        @NotBlank(message="placa é obrigatória") @Size(max=8, message="placa deve ter no máximo 8 caracteres") String placa,
        @NotBlank(message="fabricante é obrigatório") @Size(max=60) String fabricante,
        @NotBlank(message="modelo é obrigatório") @Size(max=60) String modelo,
        @NotNull(message="ano é obrigatório") @Min(value=1990, message="ano deve ser no mínimo 1990") @Max(value=2100, message="ano deve ser no máximo 2100") Short ano,
        @NotNull(message="combustivel é obrigatório e deve ser um valor permitido") Combustivel combustivel,
        @NotNull(message="idUnidade é obrigatório") @Positive(message="idUnidade deve ser positivo") Integer idUnidade
) { }
