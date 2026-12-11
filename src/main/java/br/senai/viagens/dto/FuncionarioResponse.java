package br.senai.viagens.dto;

public record FuncionarioResponse(
        Integer id,
        String cpf,
        String nome,
        String email,
        String fone,
        Integer idUnidade
) { }
