package br.senai.viagens.service;

import br.senai.viagens.model.Unidade;
import br.senai.viagens.repository.UnidadeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class UnidadeServiceTest {

    @Test
    void naoDeveExcluirUnidadeComDependencias() {
        // Arrange: configura uma unidade existente que possui funcionários ou carros.
        UnidadeRepository repository = mock(UnidadeRepository.class);
        UnidadeService service = new UnidadeService(repository, new org.modelmapper.ModelMapper());
        Unidade unidade = new Unidade("Curitiba", "PR");
        when(repository.findById(1)).thenReturn(Optional.of(unidade));
        when(repository.contarDependencias(1)).thenReturn(1L);

        // Act + Assert: a regra de negócio deve impedir a exclusão com conflito (409).
        assertThatThrownBy(() -> service.excluir(1))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(erro -> {
                    ResponseStatusException resposta = (ResponseStatusException) erro;
                    assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(resposta.getReason())
                            .isEqualTo("Não é possível excluir unidade que possua funcionários ou carros.");
                });

        // A exclusão não pode chegar ao repositório quando a regra é violada.
        verify(repository, never()).delete(unidade);
    }
}
