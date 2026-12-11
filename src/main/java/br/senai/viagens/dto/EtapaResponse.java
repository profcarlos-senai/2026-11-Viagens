package br.senai.viagens.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EtapaResponse {
    private Integer id;
    private OffsetDateTime dataChegada;
    private OffsetDateTime dataSaida;
    private String motivo;
    private String local;
    private String cidade;
    private String uf;
}
