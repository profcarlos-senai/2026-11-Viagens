package br.senai.viagens.dto;

import java.time.OffsetDateTime;

public record EtapaResponse(Integer id, OffsetDateTime dataChegada, OffsetDateTime dataSaida,
                            String motivo, String local, String cidade, String uf) { }
