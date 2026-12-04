package br.senai.viagens.dto;

import jakarta.validation.constraints.*;

public record FuncionarioRequest(
        @NotBlank(message="cpf é obrigatório") @Pattern(regexp="(?:\\d{11}|\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2})", message="cpf deve conter 11 dígitos, com ou sem pontuação") String cpf,
        @NotBlank(message="nome é obrigatório") @Size(max=150, message="nome deve ter no máximo 150 caracteres") String nome,
        @NotBlank(message="email é obrigatório") @Email(message="email deve ter formato válido") @Size(max=150) String email,
        @Size(max=20, message="fone deve ter no máximo 20 caracteres") String fone,
        @NotNull(message="idUnidade é obrigatório") @Positive(message="idUnidade deve ser positivo") Integer idUnidade
) { }
