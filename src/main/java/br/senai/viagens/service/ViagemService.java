package br.senai.viagens.service;

import br.senai.viagens.dto.*;
import br.senai.viagens.model.*;
import br.senai.viagens.repository.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.OffsetDateTime;
import java.util.Locale;

@Service
@Transactional
public class ViagemService {
    private final ViagemRepository viagens;
    private final FuncionarioRepository funcionarios;
    private final CarroRepository carros;
    private final CaronaRepository caronas;
    private final EtapaRepository etapas;
    private final UnidadeRepository unidades;

    public ViagemService(ViagemRepository viagens, FuncionarioRepository funcionarios, CarroRepository carros,
                         CaronaRepository caronas, EtapaRepository etapas, UnidadeRepository unidades) {
        this.viagens=viagens; this.funcionarios=funcionarios; this.carros=carros;
        this.caronas=caronas; this.etapas=etapas; this.unidades=unidades;
    }

    public ViagemResponse criar(ViagemRequest request) {
        validarIntervalo(request.dataInicio(),request.dataRetorno());
        validarReferencias(request.idMotorista(),request.idCarro());
        validarAgenda(null,request.idMotorista(),request.idCarro(),request.dataInicio(),request.dataRetorno());
        Viagem viagem = new Viagem(request.motivo().trim(), request.local().trim(), request.dataInicio(),
                request.dataRetorno(), request.cidadeDestino().trim(), normalizarUf(request.ufDestino()),
                request.idMotorista(), request.idCarro());
        try { return resposta(viagens.saveAndFlush(viagem)); }
        catch (DataIntegrityViolationException e) { throw conflito("Conflito ao reservar o carro ou motorista."); }
    }

    @Transactional(readOnly=true)
    public Page<ViagemResponse> listar(Integer idMotorista,Integer idCarro,Integer idUnidade,
                                       OffsetDateTime de,OffsetDateTime ate,Pageable pageable) {
        if(idUnidade!=null && !unidades.existsById(idUnidade)) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,"A unidade informada não existe.");
        if(de!=null && ate!=null && ate.isBefore(de)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"ate deve ser igual ou posterior a de.");
        return viagens.buscar(idMotorista,idCarro,idUnidade,de,ate,pageable).map(this::resposta);
    }

    @Transactional(readOnly=true)
    public ViagemResponse buscar(Integer id) { return resposta(obter(id)); }

    @Transactional(readOnly=true)
    public ViagemCompletaResponse buscarCompleta(Integer id) {
        Viagem v=obter(id);
        Funcionario f=funcionarios.findById(v.getIdMotorista()).orElseThrow();
        br.senai.viagens.model.Carro c=carros.findById(v.getIdCarro()).orElseThrow();
        var passageiros=caronas.listarDaViagem(id).stream().map(carona -> funcionarios.findById(carona.getIdFuncionario())
                .map(p -> resposta(carona, p)).orElseThrow()).toList();
        var paradas=etapas.findByViagemIdOrderByDataChegadaAsc(id).stream()
                .map(this::resposta).toList();
        return new ViagemCompletaResponse(
                v.getId(), v.getMotivo(), v.getLocal(), v.getDataInicio(), v.getDataRetorno(),
                new ViagemCompletaResponse.Destino(v.getCidadeDestino(), v.getUfDestino()),
                new ViagemCompletaResponse.Motorista(f.getId(), f.getNome(), f.getEmail(), f.getFone()),
                new ViagemCompletaResponse.Carro(c.getId(), c.getPlaca(), c.getFabricante(), c.getModelo(),
                        c.getAno(), c.getCombustivel()),
                passageiros, paradas);
    }

    public ViagemResponse atualizar(Integer id,ViagemRequest request) {
        Viagem v=obter(id);
        validarIntervalo(request.dataInicio(),request.dataRetorno());
        validarReferencias(request.idMotorista(),request.idCarro());
        if(caronas.existsByIdViagemAndIdFuncionario(id,request.idMotorista()))
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,"O motorista não pode ser carona da mesma viagem.");
        validarAgenda(id,request.idMotorista(),request.idCarro(),request.dataInicio(),request.dataRetorno());
        if(etapas.contarForaDoPeriodo(id,request.dataInicio(),request.dataRetorno())>0)
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,"O novo período deixaria uma etapa fora da viagem.");
        for(Carona carona:caronas.findByIdViagem(id)) {
            if(caronas.contarConflitosAgenda(carona.getIdFuncionario(),id,request.dataInicio(),request.dataRetorno())>0)
                throw conflito("O novo período conflita com a agenda de uma carona.");
        }
        v.atualizar(request.motivo().trim(), request.local().trim(), request.dataInicio(), request.dataRetorno(),
                request.cidadeDestino().trim(), normalizarUf(request.ufDestino()),
                request.idMotorista(), request.idCarro());
        try { return resposta(viagens.saveAndFlush(v)); }
        catch(DataIntegrityViolationException e) { throw conflito("Conflito ao atualizar a viagem."); }
    }

    public void excluir(Integer id) { viagens.delete(obter(id)); }

    private void validarAgenda(Integer ignorar,Integer motorista,Integer carro,OffsetDateTime inicio,OffsetDateTime fim) {
        if(viagens.contarConflitosCarro(carro,ignorar,inicio,fim)>0)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"O carro já possui viagem em período sobreposto.");
        if(viagens.contarConflitosMotorista(motorista,ignorar,inicio,fim)>0)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"O motorista já possui viagem em período sobreposto.");
        if(viagens.contarConflitosCarona(motorista,ignorar,inicio,fim)>0)
            throw conflito("O motorista já está como carona em viagem sobreposta.");
    }
    private void validarIntervalo(OffsetDateTime inicio,OffsetDateTime fim) {
        if(fim.isBefore(inicio)) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,"dataRetorno deve ser maior ou igual a dataInicio.");
    }
    private void validarReferencias(Integer motorista,Integer carro) {
        if(!funcionarios.existsById(motorista)) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,"O motorista informado não existe.");
        if(!carros.existsById(carro)) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,"O carro informado não existe.");
    }
    private Viagem obter(Integer id) { return viagens.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Viagem não encontrada.")); }
    private String normalizarUf(String uf) { return uf.toUpperCase(Locale.ROOT); }
    private CaronaResponse resposta(Carona carona, Funcionario funcionario) {
        return new CaronaResponse(carona.getId(), carona.getIdFuncionario(), funcionario.getNome(),
                funcionario.getEmail(), funcionario.getFone());
    }
    private EtapaResponse resposta(Etapa etapa) {
        return new EtapaResponse(etapa.getId(), etapa.getDataChegada(), etapa.getDataSaida(),
                etapa.getMotivo(), etapa.getLocal(), etapa.getCidade(), etapa.getUf());
    }
    private ViagemResponse resposta(Viagem viagem) {
        return new ViagemResponse(viagem.getId(), viagem.getMotivo(), viagem.getLocal(),
                viagem.getDataInicio(), viagem.getDataRetorno(), viagem.getCidadeDestino(),
                viagem.getUfDestino(), viagem.getIdMotorista(), viagem.getIdCarro());
    }
    private ResponseStatusException conflito(String mensagem) { return new ResponseStatusException(HttpStatus.CONFLICT,mensagem); }
}
