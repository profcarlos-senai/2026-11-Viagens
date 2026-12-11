package br.senai.viagens.dto;

import java.time.OffsetDateTime;
import tools.jackson.databind.annotation.JsonSerialize;

public record ViagemResponse(
        Integer id,
        String motivo,
        String local,
        @JsonSerialize(using = OffsetDateTimeSerializer.class) OffsetDateTime dataInicio,
        @JsonSerialize(using = OffsetDateTimeSerializer.class) OffsetDateTime dataRetorno,
        String cidadeDestino,
        String ufDestino,
        Integer idMotorista,
        Integer idCarro
) { }
