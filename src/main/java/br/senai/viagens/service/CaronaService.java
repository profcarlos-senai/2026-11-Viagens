package br.senai.viagens.service;

import br.senai.viagens.dto.CaronaRequest;
import br.senai.viagens.dto.CaronaResponse;
import br.senai.viagens.model.Carona;
import br.senai.viagens.model.Funcionario;
import br.senai.viagens.model.Viagem;
import br.senai.viagens.repository.CaronaRepository;
import br.senai.viagens.repository.FuncionarioRepository;
import br.senai.viagens.repository.ViagemRepository;
import org.modelmapper.ModelMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class CaronaService {
    private final CaronaRepository caronas;
    private final ViagemRepository viagens;
    private final FuncionarioRepository funcionarios;
    private final ModelMapper modelMapper;

    public CaronaService(CaronaRepository caronas, ViagemRepository viagens, FuncionarioRepository funcionarios,
                         ModelMapper modelMapper) {
        this.caronas=caronas;
        this.viagens=viagens;
        this.funcionarios=funcionarios;
        this.modelMapper=modelMapper;
    }

    public CaronaResponse adicionar(Integer idViagem, CaronaRequest request) {
        Viagem viagem = obterViagem(idViagem);
        Funcionario funcionario = funcionarios.findById(request.idFuncionario()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "O funcionário informado não existe."));
        if (viagem.getIdMotorista().equals(funcionario.getId()))
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "O motorista não pode ser carona da própria viagem.");
        if (caronas.existsByIdViagemAndIdFuncionario(idViagem, funcionario.getId()))
            throw conflito("RN-CR-02", "Este funcionário já está cadastrado como carona nesta viagem.");
        if (caronas.contarConflitosComCaronas(funcionario.getId(), idViagem, viagem.getDataInicio(), viagem.getDataRetorno()) > 0)
            throw conflito("RN-CR-04", "O funcionário já é carona em outra viagem de período sobreposto.");
        if (caronas.contarConflitosComMotorista(funcionario.getId(), idViagem, viagem.getDataInicio(), viagem.getDataRetorno()) > 0)
            throw conflito("RN-CR-05", "O funcionário já dirige outra viagem de período sobreposto.");
        try {
            Carona carona = modelMapper.map(request, Carona.class);
            carona.associarAViagem(idViagem);
            Carona salva = caronas.saveAndFlush(carona);
            return resposta(salva, funcionario);
        } catch (DataIntegrityViolationException e) {
            throw conflito("RN-EX-03", "Não foi possível adicionar a carona por conflito de integridade.");
        }
    }

    @Transactional(readOnly=true)
    public List<CaronaResponse> listar(Integer idViagem) {
        obterViagem(idViagem);
        return caronas.listarDaViagem(idViagem).stream()
                .map(carona -> resposta(carona, funcionarios.findById(carona.getIdFuncionario()).orElseThrow()))
                .toList();
    }

    public void remover(Integer idViagem, Integer idCarona) {
        obterViagem(idViagem);
        Carona carona = caronas.findById(idCarona).filter(c -> c.getIdViagem().equals(idViagem))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Carona não encontrada nesta viagem."));
        caronas.delete(carona);
    }

    private Viagem obterViagem(Integer id) {
        return viagens.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Viagem não encontrada."));
    }
    private CaronaResponse resposta(Carona carona, Funcionario funcionario) {
        CaronaResponse response = modelMapper.map(carona, CaronaResponse.class);
        response.setNome(funcionario.getNome());
        response.setEmail(funcionario.getEmail());
        response.setFone(funcionario.getFone());
        return response;
    }
    private br.senai.viagens.exception.RegraNegocioException conflito(String codigo,String mensagem) { return new br.senai.viagens.exception.RegraNegocioException(HttpStatus.CONFLICT,codigo,mensagem); }
}
