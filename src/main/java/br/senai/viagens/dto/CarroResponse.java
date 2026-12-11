package br.senai.viagens.dto;

import br.senai.viagens.model.Combustivel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CarroResponse {
    private Integer id;
    private String placa;
    private String fabricante;
    private String modelo;
    private Short ano;
    private Combustivel combustivel;
    private Integer idUnidade;
}
