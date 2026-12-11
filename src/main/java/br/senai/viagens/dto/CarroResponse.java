package br.senai.viagens.dto;

import br.senai.viagens.model.Combustivel;

public record CarroResponse(
        Integer id,
        String placa,
        String fabricante,
        String modelo,
        Short ano,
        Combustivel combustivel,
        Integer idUnidade
) { }
