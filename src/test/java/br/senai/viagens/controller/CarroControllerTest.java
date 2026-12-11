package br.senai.viagens.controller;

import br.senai.viagens.dto.CarroRequest;
import br.senai.viagens.dto.CarroResponse;
import br.senai.viagens.model.Combustivel;
import br.senai.viagens.service.CarroService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CarroController.class)
class CarroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CarroService carroService;

    @Test
    void deveRetornar201ComLocation_quandoCriarCarroComLimitesValidos() throws Exception {
        given(carroService.criar(any(CarroRequest.class))).willReturn(carroResponse(1));
        String placa = "A".repeat(8);
        String fabricante = "F".repeat(60);
        String modelo = "M".repeat(60);

        for (short ano : new short[]{1990, 2100}) {
            for (Combustivel combustivel : Combustivel.values()) {
                mockMvc.perform(post("/carros")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload("\"" + placa + "\"", "\"" + fabricante + "\"", "\"" + modelo + "\"",
                                        Short.toString(ano), "\"" + combustivel.name() + "\"", "1")))
                        .andExpect(status().isCreated())
                        .andExpect(header().string("Location", endsWith("/carros/1")))
                        .andExpect(jsonPath("$.ano").value(2024))
                        .andExpect(jsonPath("$.combustivel").value("flex"));
            }
        }

        ArgumentCaptor<CarroRequest> captor = ArgumentCaptor.forClass(CarroRequest.class);
        verify(carroService, org.mockito.Mockito.times(12)).criar(captor.capture());
        assertThat(captor.getAllValues())
                .allSatisfy(request -> {
                    assertThat(request.placa()).hasSize(8);
                    assertThat(request.fabricante()).hasSize(60);
                    assertThat(request.modelo()).hasSize(60);
                    assertThat(request.idUnidade()).isPositive();
                });
        assertThat(captor.getAllValues()).extracting(CarroRequest::ano)
                .contains(Short.valueOf((short) 1990), Short.valueOf((short) 2100));
        assertThat(captor.getAllValues()).extracting(CarroRequest::combustivel)
                .containsAll(List.of(Combustivel.values()));
    }

    @Test
    void deveRetornar400ComErroDoCampo_quandoFalharValidacaoDoCarroRequest() throws Exception {
        List<InvalidPayload> invalidos = List.of(
                new InvalidPayload(payload("\"\"", "\"Fabricante\"", "\"Modelo\"", "2024", "\"flex\"", "1"), "placa"),
                new InvalidPayload(payload("\"   \"", "\"Fabricante\"", "\"Modelo\"", "2024", "\"flex\"", "1"), "placa"),
                new InvalidPayload(payload("\"" + "P".repeat(9) + "\"", "\"Fabricante\"", "\"Modelo\"", "2024", "\"flex\"", "1"), "placa"),
                new InvalidPayload(payload("\"ABC1234\"", "\"\"", "\"Modelo\"", "2024", "\"flex\"", "1"), "fabricante"),
                new InvalidPayload(payload("\"ABC1234\"", "null", "\"Modelo\"", "2024", "\"flex\"", "1"), "fabricante"),
                new InvalidPayload(payload("\"ABC1234\"", "\"" + "F".repeat(61) + "\"", "\"Modelo\"", "2024", "\"flex\"", "1"), "fabricante"),
                new InvalidPayload(payload("\"ABC1234\"", "\"Fabricante\"", "\"\"", "2024", "\"flex\"", "1"), "modelo"),
                new InvalidPayload(payload("\"ABC1234\"", "\"Fabricante\"", "\"" + "M".repeat(61) + "\"", "2024", "\"flex\"", "1"), "modelo"),
                new InvalidPayload(payload("\"ABC1234\"", "\"Fabricante\"", "\"Modelo\"", "null", "\"flex\"", "1"), "ano"),
                new InvalidPayload(payload("\"ABC1234\"", "\"Fabricante\"", "\"Modelo\"", "1989", "\"flex\"", "1"), "ano"),
                new InvalidPayload(payload("\"ABC1234\"", "\"Fabricante\"", "\"Modelo\"", "2101", "\"flex\"", "1"), "ano"),
                new InvalidPayload(payload("\"ABC1234\"", "\"Fabricante\"", "\"Modelo\"", "2024", "null", "1"), "combustivel"),
                new InvalidPayload(payload("\"ABC1234\"", "\"Fabricante\"", "\"Modelo\"", "2024", "\"flex\"", "null"), "idUnidade"),
                new InvalidPayload(payload("\"ABC1234\"", "\"Fabricante\"", "\"Modelo\"", "2024", "\"flex\"", "0"), "idUnidade"),
                new InvalidPayload(payload("\"ABC1234\"", "\"Fabricante\"", "\"Modelo\"", "2024", "\"flex\"", "-1"), "idUnidade")
        );

        for (InvalidPayload invalido : invalidos) {
            assertValidacaoRejeitada(invalido.json(), invalido.campo());
        }

        verify(carroService, never()).criar(any(CarroRequest.class));
    }

    @Test
    void deveRetornar400_quandoCombustivelNaoPertencerAoEnum() throws Exception {
        mockMvc.perform(post("/carros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload("\"ABC1234\"", "\"Fabricante\"", "\"Modelo\"", "2024", "\"agua\"", "1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(carroService, never()).criar(any(CarroRequest.class));
    }

    @Test
    void deveRetornar200_quandoListarComFiltrosEPaginacao() throws Exception {
        Page<CarroResponse> pagina = new PageImpl<>(
                List.of(carroResponse(1)),
                PageRequest.of(0, 10),
                1);
        given(carroService.listar(eq(2), eq(Combustivel.flex), any(Pageable.class))).willReturn(pagina);

        mockMvc.perform(get("/carros")
                        .param("idUnidade", "2")
                        .param("combustivel", "flex")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].placa").value("ABC1234"))
                .andExpect(jsonPath("$.content[0].combustivel").value("flex"))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.number").value(0));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(carroService).listar(eq(2), eq(Combustivel.flex), pageableCaptor.capture());
        assertThat(pageableCaptor.getValue().getPageNumber()).isZero();
        assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(10);
    }

    @Test
    void deveRetornar400_quandoFiltroDeCombustivelForInvalido() throws Exception {
        mockMvc.perform(get("/carros").param("combustivel", "agua"))
                .andExpect(status().isBadRequest());

        verify(carroService, never()).listar(any(), any(), any(Pageable.class));
    }

    @Test
    void deveRetornarListaDeCarrosDisponiveis_quandoReceberDatasComOffset() throws Exception {
        OffsetDateTime inicio = OffsetDateTime.parse("2026-01-12T08:30:00-03:00");
        OffsetDateTime fim = OffsetDateTime.parse("2026-01-14T19:00:00-03:00");
        given(carroService.listarDisponiveis(inicio, fim)).willReturn(List.of(carroResponse(1)));

        mockMvc.perform(get("/carros/disponiveis")
                        .param("inicio", inicio.toString())
                        .param("fim", fim.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].placa").value("ABC1234"));

        ArgumentCaptor<OffsetDateTime> inicioCaptor = ArgumentCaptor.forClass(OffsetDateTime.class);
        ArgumentCaptor<OffsetDateTime> fimCaptor = ArgumentCaptor.forClass(OffsetDateTime.class);
        verify(carroService).listarDisponiveis(inicioCaptor.capture(), fimCaptor.capture());
        assertThat(inicioCaptor.getValue()).isEqualTo(inicio);
        assertThat(fimCaptor.getValue()).isEqualTo(fim);
    }

    @Test
    void deveRetornar400_quandoFaltaremDatasParaConsultarDisponibilidade() throws Exception {
        mockMvc.perform(get("/carros/disponiveis"))
                .andExpect(status().isBadRequest());

        verify(carroService, never()).listarDisponiveis(any(), any());
    }

    @Test
    void deveRetornar400_quandoDataDaDisponibilidadeNaoForIso8601() throws Exception {
        mockMvc.perform(get("/carros/disponiveis")
                        .param("inicio", "12/01/2026")
                        .param("fim", "14/01/2026"))
                .andExpect(status().isBadRequest());

        verify(carroService, never()).listarDisponiveis(any(), any());
    }

    @Test
    void deveRetornarCarro_quandoBuscarPorIdExistente() throws Exception {
        given(carroService.buscarPorId(1)).willReturn(carroResponse(1));

        mockMvc.perform(get("/carros/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.placa").value("ABC1234"))
                .andExpect(jsonPath("$.fabricante").value("Toyota"))
                .andExpect(jsonPath("$.modelo").value("Corolla"))
                .andExpect(jsonPath("$.ano").value(2024))
                .andExpect(jsonPath("$.combustivel").value("flex"))
                .andExpect(jsonPath("$.idUnidade").value(2));

        verify(carroService).buscarPorId(1);
    }

    @Test
    void deveRetornar404_quandoBuscarCarroInexistente() throws Exception {
        given(carroService.buscarPorId(99))
                .willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Carro não encontrado."));

        mockMvc.perform(get("/carros/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        verify(carroService).buscarPorId(99);
    }

    @Test
    void deveRetornar200_quandoAtualizarCarroValido() throws Exception {
        CarroResponse atualizado = carroResponse(1);
        atualizado.setPlaca("XYZ9876");
        given(carroService.atualizar(eq(1), any(CarroRequest.class))).willReturn(atualizado);

        mockMvc.perform(put("/carros/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload("\"XYZ9876\"", "\"Toyota\"", "\"Corolla\"", "2024", "\"flex\"", "2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.placa").value("XYZ9876"));

        ArgumentCaptor<CarroRequest> captor = ArgumentCaptor.forClass(CarroRequest.class);
        verify(carroService).atualizar(eq(1), captor.capture());
        assertThat(captor.getValue()).isEqualTo(
                new CarroRequest("XYZ9876", "Toyota", "Corolla", (short) 2024, Combustivel.flex, 2));
    }

    @Test
    void deveRetornar400ENaoAtualizar_quandoPayloadDoPutForInvalido() throws Exception {
        mockMvc.perform(put("/carros/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload("\"ABC1234\"", "\"Toyota\"", "\"Corolla\"", "2101", "\"flex\"", "2")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[*].campo", hasItem("ano")));

        verify(carroService, never()).atualizar(eq(1), any(CarroRequest.class));
    }

    @Test
    void deveRetornar204_quandoExcluirCarro() throws Exception {
        mockMvc.perform(delete("/carros/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(carroService).excluir(1);
    }

    private void assertValidacaoRejeitada(String json, String campo) throws Exception {
        mockMvc.perform(post("/carros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erros[*].campo", hasItem(campo)));
    }

    private static String payload(String placa, String fabricante, String modelo,
                                  String ano, String combustivel, String idUnidade) {
        return """
                {
                  "placa": %s,
                  "fabricante": %s,
                  "modelo": %s,
                  "ano": %s,
                  "combustivel": %s,
                  "idUnidade": %s
                }
                """.formatted(placa, fabricante, modelo, ano, combustivel, idUnidade);
    }

    private static CarroResponse carroResponse(Integer id) {
        return new CarroResponse(id, "ABC1234", "Toyota", "Corolla",
                (short) 2024, Combustivel.flex, 2);
    }

    private record InvalidPayload(String json, String campo) { }
}
