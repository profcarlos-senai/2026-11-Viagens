package br.senai.viagens.controller;

import br.senai.viagens.dto.UnidadeRequest;
import br.senai.viagens.dto.UnidadeResponse;
import br.senai.viagens.service.UnidadeService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UnidadeController.class)
public class UnidadeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UnidadeService unidadeService;

    @Test
    void deveRetornar201ComLocation_quandoCriarUnidadeValida() throws Exception {
        UnidadeResponse criada = new UnidadeResponse(1, "Curitiba", "PR");
        given(unidadeService.criar(any(UnidadeRequest.class))).willReturn(criada);

        mockMvc.perform(post("/unidades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "cidade": "Curitiba",
                                  "uf": "PR"
                                }
                                """))
                .andExpect(status().isCreated()) // 201
                .andExpect(header().string("Location", endsWith("/unidades/1")))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.cidade").value("Curitiba"))
                .andExpect(jsonPath("$.uf").value("PR"));

        ArgumentCaptor<UnidadeRequest> captor = ArgumentCaptor.forClass(UnidadeRequest.class);
        verify(unidadeService).criar(captor.capture());
        assertThat(captor.getValue()).isEqualTo(new UnidadeRequest("Curitiba", "PR"));
    }

    @Test
    void deveRetornar400ComListaDeErros_quandoCamposForemInvalidos() throws Exception {
        mockMvc.perform(post("/unidades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "cidade": "",
                                  "uf": "PRR"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erros").isArray())
                .andExpect(jsonPath("$.erros[?(@.campo == 'cidade')]").exists())
                .andExpect(jsonPath("$.erros[?(@.campo == 'uf')]").exists());

        verify(unidadeService, never()).criar(any(UnidadeRequest.class));
    }

    @Test
    void deveRetornar200ComPagina_quandoListarComFiltroUf() throws Exception {
        Page<UnidadeResponse> pagina = new PageImpl<>(
                List.of(new UnidadeResponse(1, "Curitiba", "PR")),
                org.springframework.data.domain.PageRequest.of(0, 10),
                1);
        given(unidadeService.listar(eq("PR"), any(Pageable.class))).willReturn(pagina);

        mockMvc.perform(get("/unidades")
                        .param("uf", "PR")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].cidade").value("Curitiba"))
                .andExpect(jsonPath("$.content[0].uf").value("PR"))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.number").value(0));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(unidadeService).listar(eq("PR"), captor.capture());
        assertThat(captor.getValue().getPageNumber()).isEqualTo(0);
        assertThat(captor.getValue().getPageSize()).isEqualTo(10);
    }

    @Test
    void deveRetornarUnidade_quandoBuscarPeloIdUm() throws Exception {
        // ARRANGE - arranja (prepara)
        UnidadeResponse resposta = new UnidadeResponse(1, "Quixeramobim", "CE");
        given(unidadeService.buscarPorId(1)).willReturn(resposta);

        // ACT - atua (executa a ação que tô testando)
        mockMvc.perform(get("/unidades/1"))
        // ASSERT - atesta que o resultado é o esperado
                .andExpect(status().isOk()) // 200
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.cidade").value("Quixeramobim"))
                .andExpect(jsonPath("$.uf").value("CE"));

        // essa é uma verificação adicional
        verify(unidadeService).buscarPorId(1);
    }

    @Test
    void deveRetornar404_quandoBuscarUnidadeInexistente() throws Exception {
        given(unidadeService.buscarPorId(99))
                .willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Unidade não encontrada."));

        mockMvc.perform(get("/unidades/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        verify(unidadeService).buscarPorId(99);
    }

    @Test
    void deveRetornar200_quandoAtualizarUnidade() throws Exception {
        UnidadeResponse atualizada = new UnidadeResponse(1, "Londrina", "PR");
        given(unidadeService.atualizar(eq(1), any(UnidadeRequest.class))).willReturn(atualizada);

        mockMvc.perform(put("/unidades/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "cidade": "Londrina",
                                  "uf": "PR"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.cidade").value("Londrina"))
                .andExpect(jsonPath("$.uf").value("PR"));

        ArgumentCaptor<UnidadeRequest> captor = ArgumentCaptor.forClass(UnidadeRequest.class);
        verify(unidadeService).atualizar(eq(1), captor.capture());
        assertThat(captor.getValue()).isEqualTo(new UnidadeRequest("Londrina", "PR"));
    }

    @Test
    void deveRetornar204_quandoExcluirUnidade() throws Exception {
        mockMvc.perform(delete("/unidades/1"))
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$").doesNotExist());

        verify(unidadeService).excluir(1);
    }

    @Test
    void deveRetornar409ComCodigo_quandoUnidadeDuplicada() throws Exception {
        given(unidadeService.criar(any(UnidadeRequest.class)))
                .willThrow(new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Já existe uma unidade nessa cidade e UF."));

        mockMvc.perform(post("/unidades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "cidade": "Curitiba",
                                  "uf": "PR"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.codigo").value("RN-UN-03"));
    }
}
