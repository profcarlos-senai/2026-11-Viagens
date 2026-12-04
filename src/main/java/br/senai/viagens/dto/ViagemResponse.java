package br.senai.viagens.dto;

import java.time.OffsetDateTime;

public record ViagemResponse(Integer id, String motivo, String local, OffsetDateTime dataInicio,
                             OffsetDateTime dataRetorno, String cidadeDestino, String ufDestino,
                             Integer idMotorista, Integer idCarro) { }
