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
public class ViagemResponse {
    private Integer id;
    private String motivo;
    private String local;
    private OffsetDateTime dataInicio;
    private OffsetDateTime dataRetorno;
    private String cidadeDestino;
    private String ufDestino;
    private Integer idMotorista;
    private Integer idCarro;
}
