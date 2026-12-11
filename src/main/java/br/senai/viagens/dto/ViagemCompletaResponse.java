package br.senai.viagens.dto;

import br.senai.viagens.model.Combustivel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ViagemCompletaResponse {
    private Integer id;
    private String motivo;
    private String local;
    private OffsetDateTime dataInicio;
    private OffsetDateTime dataRetorno;
    private Destino destino;
    private Motorista motorista;
    private Carro carro;
    private List<CaronaResponse> caronas;
    private List<EtapaResponse> etapas;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Destino {
        private String cidade;
        private String uf;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Motorista {
        private Integer id;
        private String nome;
        private String email;
        private String fone;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Carro {
        private Integer id;
        private String placa;
        private String fabricante;
        private String modelo;
        private Short ano;
        private Combustivel combustivel;
    }
}
