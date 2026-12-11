package br.senai.viagens.service;

import br.senai.viagens.dto.UnidadeRequest;
import br.senai.viagens.dto.UnidadeResponse;
import br.senai.viagens.model.Unidade;
import br.senai.viagens.repository.UnidadeRepository;
import org.modelmapper.ModelMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
@Transactional
public class UnidadeService {
    private final UnidadeRepository repository;
    private final ModelMapper modelMapper;

    public UnidadeService(UnidadeRepository repository, ModelMapper modelMapper) {
        this.repository = repository;
        this.modelMapper = modelMapper;
    }

    public UnidadeResponse criar(UnidadeRequest request) {
        String cidade = request.cidade().trim();
        String uf = normalizarUf(request.uf());
        validarUnicidade(cidade, uf, null);
        Unidade unidade = modelMapper.map(request, Unidade.class);
        normalizar(unidade);
        try {
            return toResponse(repository.save(unidade));
        } catch (DataIntegrityViolationException e) {
            throw conflito("Já existe uma unidade nessa cidade e UF.");
        }
    }

    @Transactional(readOnly = true)
    public Page<UnidadeResponse> listar(String uf, Pageable pageable) {
        return repository.buscarPorUf(uf == null || uf.isBlank() ? null : normalizarUf(uf), pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public UnidadeResponse buscarPorId(Integer id) { return toResponse(obter(id)); }

    public UnidadeResponse atualizar(Integer id, UnidadeRequest request) {
        Unidade unidade = obter(id);
        String cidade = request.cidade().trim();
        String uf = normalizarUf(request.uf());
        validarUnicidade(cidade, uf, id);
        modelMapper.map(request, unidade);
        normalizar(unidade);
        try {
            return toResponse(repository.save(unidade));
        } catch (DataIntegrityViolationException e) {
            throw conflito("Já existe uma unidade nessa cidade e UF.");
        }
    }

    public void excluir(Integer id) {
        Unidade unidade = obter(id);
        if (repository.contarDependencias(id) > 0) {
            throw conflito("Não é possível excluir unidade que possua funcionários ou carros.");
        }
        repository.delete(unidade);
    }

    private Unidade obter(Integer id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Unidade não encontrada."));
    }

    private void validarUnicidade(String cidade, String uf, Integer id) {
        boolean existe = id == null
                ? repository.existsByCidadeIgnoreCaseAndUfIgnoreCase(cidade, uf)
                : repository.existsByCidadeIgnoreCaseAndUfIgnoreCaseAndIdNot(cidade, uf, id);
        if (existe) throw conflito("Já existe uma unidade nessa cidade e UF.");
    }

    private String normalizarUf(String uf) { return uf.toUpperCase(Locale.ROOT); }
    private void normalizar(Unidade unidade) {
        unidade.atualizar(unidade.getCidade().trim(), normalizarUf(unidade.getUf()));
    }
    private UnidadeResponse toResponse(Unidade unidade) { return modelMapper.map(unidade, UnidadeResponse.class); }
    private ResponseStatusException conflito(String mensagem) {
        return new ResponseStatusException(HttpStatus.CONFLICT, mensagem);
    }
}
