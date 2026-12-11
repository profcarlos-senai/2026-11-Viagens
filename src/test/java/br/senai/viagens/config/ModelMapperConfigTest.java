package br.senai.viagens.config;

import br.senai.viagens.dto.*;
import br.senai.viagens.model.*;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ModelMapperConfigTest {
    private final org.modelmapper.ModelMapper modelMapper = new ModelMapperConfig().modelMapper();

    @Test
    void mapsRequestRecordsToModels() {
        OffsetDateTime data = OffsetDateTime.parse("2026-01-12T08:30:00-03:00");

        Unidade unidade = modelMapper.map(new UnidadeRequest("Curitiba", "PR"), Unidade.class);
        assertEquals("Curitiba", unidade.getCidade());
        assertEquals("PR", unidade.getUf());

        Funcionario funcionario = modelMapper.map(
                new FuncionarioRequest("12345678901", "Ana", "ana@example.com", null, 2),
                Funcionario.class);
        assertEquals("12345678901", funcionario.getCpf());
        assertEquals(2, funcionario.getIdUnidade());

        Carro carro = modelMapper.map(
                new CarroRequest("ABC1234", "Marca", "Modelo", (short) 2024, Combustivel.flex, 2),
                Carro.class);
        assertEquals("ABC1234", carro.getPlaca());
        assertEquals(Combustivel.flex, carro.getCombustivel());

        Viagem viagem = modelMapper.map(
                new ViagemRequest("Trabalho", "Empresa", data, data, "Curitiba", "PR", 3, 4),
                Viagem.class);
        assertEquals(data, viagem.getDataInicio());
        assertEquals(3, viagem.getIdMotorista());
        assertEquals(4, viagem.getIdCarro());

        Etapa etapa = modelMapper.map(
                new EtapaRequest(data, data, "Reunião", "Empresa", "Curitiba", "PR"),
                Etapa.class);
        assertEquals(data, etapa.getDataChegada());
        assertEquals("Reunião", etapa.getMotivo());

        Carona carona = modelMapper.map(new CaronaRequest(5), Carona.class);
        assertEquals(5, carona.getIdFuncionario());
    }

    @Test
    void mapsModelsToResponses() {
        OffsetDateTime data = OffsetDateTime.parse("2026-01-12T08:30:00-03:00");

        UnidadeResponse unidade = modelMapper.map(new Unidade("Curitiba", "PR"), UnidadeResponse.class);
        assertEquals("Curitiba", unidade.getCidade());

        FuncionarioResponse funcionario = modelMapper.map(
                new Funcionario("12345678901", "Ana", "ana@example.com", null, 2),
                FuncionarioResponse.class);
        assertEquals("Ana", funcionario.getNome());

        CarroResponse carro = modelMapper.map(
                new Carro("ABC1234", "Marca", "Modelo", (short) 2024, Combustivel.flex, 2),
                CarroResponse.class);
        assertEquals(Combustivel.flex, carro.getCombustivel());

        ViagemResponse viagem = modelMapper.map(
                new Viagem("Trabalho", "Empresa", data, data, "Curitiba", "PR", 3, 4),
                ViagemResponse.class);
        assertEquals(3, viagem.getIdMotorista());
        assertEquals(4, viagem.getIdCarro());

        EtapaResponse etapa = modelMapper.map(
                new Etapa(1, data, data, "Reunião", "Empresa", "Curitiba", "PR"),
                EtapaResponse.class);
        assertEquals("Reunião", etapa.getMotivo());

        ViagemCompletaResponse.Motorista motorista = modelMapper.map(
                new Funcionario("12345678901", "Ana", "ana@example.com", null, 2),
                ViagemCompletaResponse.Motorista.class);
        assertEquals("Ana", motorista.getNome());

        ViagemCompletaResponse.Carro carroCompleto = modelMapper.map(
                new Carro("ABC1234", "Marca", "Modelo", (short) 2024, Combustivel.flex, 2),
                ViagemCompletaResponse.Carro.class);
        assertEquals("ABC1234", carroCompleto.getPlaca());

        CaronaResponse carona = modelMapper.map(new Carona(1, 2), CaronaResponse.class);
        assertEquals(2, carona.getIdFuncionario());

        ViagemCompletaResponse viagemCompleta = modelMapper.map(
                new Viagem("Trabalho", "Empresa", data, data, "Curitiba", "PR", 3, 4),
                ViagemCompletaResponse.class);
        assertEquals("Trabalho", viagemCompleta.getMotivo());
    }
}
