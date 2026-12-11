package br.senai.viagens.dto;

import java.time.OffsetDateTime;
import tools.jackson.databind.annotation.JsonSerialize;

public record EtapaResponse(
        Integer id,
        @JsonSerialize(using = OffsetDateTimeSerializer.class) OffsetDateTime dataChegada,
        @JsonSerialize(using = OffsetDateTimeSerializer.class) OffsetDateTime dataSaida,
        String motivo,
        String local,
        String cidade,
        String uf
) { }
