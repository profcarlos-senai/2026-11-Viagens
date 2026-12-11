package br.senai.viagens.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CaronaResponse {
    private Integer id;
    private Integer idFuncionario;
    private String nome;
    private String email;
    private String fone;
}
