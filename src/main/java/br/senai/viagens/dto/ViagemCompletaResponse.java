package br.senai.viagens.dto;

import br.senai.viagens.model.Combustivel;
import java.time.OffsetDateTime;
import java.util.List;
import tools.jackson.databind.annotation.JsonSerialize;

public record ViagemCompletaResponse(
        Integer id,
        String motivo,
        String local,
        @JsonSerialize(using = OffsetDateTimeSerializer.class) OffsetDateTime dataInicio,
        @JsonSerialize(using = OffsetDateTimeSerializer.class) OffsetDateTime dataRetorno,
        Destino destino,
        Motorista motorista,
        Carro carro,
        List<CaronaResponse> caronas,
        List<EtapaResponse> etapas
) {
    public record Destino(String cidade, String uf) { }

    public record Motorista(Integer id, String nome, String email, String fone) { }

    public record Carro(Integer id, String placa, String fabricante, String modelo, Short ano, Combustivel combustivel) { }
}
