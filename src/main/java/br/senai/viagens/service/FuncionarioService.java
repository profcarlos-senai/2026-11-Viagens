package br.senai.viagens.service;

import br.senai.viagens.dto.FuncionarioRequest;
import br.senai.viagens.dto.FuncionarioResponse;
import br.senai.viagens.model.Funcionario;
import br.senai.viagens.repository.FuncionarioRepository;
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
public class FuncionarioService {
    private final FuncionarioRepository funcionarios;
    private final UnidadeRepository unidades;
    private final ModelMapper modelMapper;

    public FuncionarioService(FuncionarioRepository funcionarios, UnidadeRepository unidades, ModelMapper modelMapper) {
        this.funcionarios = funcionarios;
        this.unidades = unidades;
        this.modelMapper = modelMapper;
    }

    public FuncionarioResponse criar(FuncionarioRequest request) {
        validarUnidade(request.idUnidade());
        String cpf = normalizarCpf(request.cpf());
        String email = request.email().trim();
        validarUnicidade(cpf, email, null);
        Funcionario funcionario = modelMapper.map(request, Funcionario.class);
        normalizar(funcionario);
        try {
            return resposta(funcionarios.saveAndFlush(funcionario));
        } catch (DataIntegrityViolationException e) {
            throw conflito("CPF ou e-mail já cadastrado.");
        }
    }

    @Transactional(readOnly = true)
    public Page<FuncionarioResponse> listar(Integer idUnidade, String nome, Pageable pageable) {
        return funcionarios.buscar(idUnidade, nome == null || nome.isBlank() ? null : nome.trim(), pageable).map(this::resposta);
    }

    @Transactional(readOnly = true)
    public FuncionarioResponse buscarPorId(Integer id) { return resposta(obter(id)); }

    public FuncionarioResponse atualizar(Integer id, FuncionarioRequest request) {
        Funcionario funcionario = obter(id);
        validarUnidade(request.idUnidade());
        String cpf = normalizarCpf(request.cpf());
        String email = request.email().trim();
        validarUnicidade(cpf, email, id);
        modelMapper.map(request, funcionario);
        normalizar(funcionario);
        try { return resposta(funcionarios.saveAndFlush(funcionario)); }
        catch (DataIntegrityViolationException e) { throw conflito("CPF ou e-mail já cadastrado."); }
    }

    public void excluir(Integer id) {
        Funcionario funcionario = obter(id);
        if (funcionarios.contarViagens(id) > 0)
            throw conflito("Não é possível excluir funcionário que seja motorista ou carona em uma viagem.");
        funcionarios.delete(funcionario);
    }

    private Funcionario obter(Integer id) {
        return funcionarios.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Funcionário não encontrado."));
    }
    private void validarUnidade(Integer id) {
        if (!unidades.existsById(id)) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "A unidade informada não existe.");
    }
    private void validarUnicidade(String cpf, String email, Integer id) {
        boolean cpfDuplicado = id == null ? funcionarios.existsByCpf(cpf) : funcionarios.existsByCpfAndIdNot(cpf, id);
        boolean emailDuplicado = id == null ? funcionarios.existsByEmailIgnoreCase(email) : funcionarios.existsByEmailIgnoreCaseAndIdNot(email, id);
        if (cpfDuplicado || emailDuplicado) throw conflito("CPF ou e-mail já cadastrado.");
    }
    private String normalizarCpf(String cpf) { return cpf.replaceAll("\\D", ""); }
    private String normalizarFone(String fone) { return fone == null || fone.isBlank() ? null : fone.trim(); }
    private void normalizar(Funcionario funcionario) {
        funcionario.atualizar(normalizarCpf(funcionario.getCpf()), funcionario.getNome().trim(),
                funcionario.getEmail().trim(), normalizarFone(funcionario.getFone()), funcionario.getIdUnidade());
    }
    private FuncionarioResponse resposta(Funcionario f) { return modelMapper.map(f, FuncionarioResponse.class); }
    private ResponseStatusException conflito(String mensagem) { return new ResponseStatusException(HttpStatus.CONFLICT, mensagem); }
}
