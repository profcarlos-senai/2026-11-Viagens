package br.senai.viagens.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FuncionarioResponse {
    private Integer id;
    private String cpf;
    private String nome;
    private String email;
    private String fone;
    private Integer idUnidade;
}
