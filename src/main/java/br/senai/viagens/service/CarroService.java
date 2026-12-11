package br.senai.viagens.service;

import br.senai.viagens.dto.CarroRequest;
import br.senai.viagens.dto.CarroResponse;
import br.senai.viagens.model.Carro;
import br.senai.viagens.model.Combustivel;
import br.senai.viagens.repository.CarroRepository;
import br.senai.viagens.repository.UnidadeRepository;
import org.modelmapper.ModelMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@Transactional
public class CarroService {
    private final CarroRepository carros;
    private final UnidadeRepository unidades;
    private final ModelMapper modelMapper;

    public CarroService(CarroRepository carros, UnidadeRepository unidades, ModelMapper modelMapper) {
        this.carros=carros;
        this.unidades=unidades;
        this.modelMapper=modelMapper;
    }

    public CarroResponse criar(CarroRequest request) {
        validarUnidade(request.idUnidade());
        String placa = normalizarPlaca(request.placa());
        validarPlaca(placa, null);
        Carro carro = modelMapper.map(request, Carro.class);
        normalizar(carro);
        try { return resposta(carros.saveAndFlush(carro)); }
        catch (DataIntegrityViolationException e) { throw conflito("Placa já cadastrada."); }
    }

    @Transactional(readOnly = true)
    public Page<CarroResponse> listar(Integer idUnidade, Combustivel combustivel, Pageable pageable) {
        return carros.buscar(idUnidade, combustivel, pageable).map(this::resposta);
    }

    @Transactional(readOnly = true)
    public List<CarroResponse> listarDisponiveis(OffsetDateTime inicio, OffsetDateTime fim) {
        if (fim.isBefore(inicio)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fim deve ser igual ou posterior a inicio.");
        return carros.buscarDisponiveis(inicio, fim).stream().map(this::resposta).toList();
    }

    @Transactional(readOnly = true)
    public CarroResponse buscarPorId(Integer id) { return resposta(obter(id)); }

    public CarroResponse atualizar(Integer id, CarroRequest request) {
        Carro carro = obter(id);
        validarUnidade(request.idUnidade());
        String placa = normalizarPlaca(request.placa());
        validarPlaca(placa, id);
        modelMapper.map(request, carro);
        normalizar(carro);
        try { return resposta(carros.saveAndFlush(carro)); }
        catch (DataIntegrityViolationException e) { throw conflito("Placa já cadastrada."); }
    }

    public void excluir(Integer id) {
        Carro carro = obter(id);
        if (carros.contarViagens(id) > 0) throw conflito("Não é possível excluir carro que esteja associado a uma viagem.");
        carros.delete(carro);
    }

    private Carro obter(Integer id) { return carros.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Carro não encontrado.")); }
    private void validarUnidade(Integer id) { if (!unidades.existsById(id)) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "A unidade informada não existe."); }
    private String normalizarPlaca(String placa) { return placa.replaceAll("\\s", "").toUpperCase(java.util.Locale.ROOT); }
    private void normalizar(Carro carro) {
        carro.atualizar(normalizarPlaca(carro.getPlaca()), carro.getFabricante().trim(), carro.getModelo().trim(),
                carro.getAno(), carro.getCombustivel(), carro.getIdUnidade());
    }
    private void validarPlaca(String placa, Integer id) {
        boolean existe = id == null ? carros.existsByPlaca(placa) : carros.existsByPlacaAndIdNot(placa, id);
        if (existe) throw conflito("Placa já cadastrada.");
    }
    private CarroResponse resposta(Carro c) { return modelMapper.map(c, CarroResponse.class); }
    private ResponseStatusException conflito(String mensagem) { return new ResponseStatusException(HttpStatus.CONFLICT, mensagem); }
}
