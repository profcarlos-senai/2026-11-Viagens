package br.senai.viagens.service;

import br.senai.viagens.dto.EtapaRequest;
import br.senai.viagens.dto.EtapaResponse;
import br.senai.viagens.model.Etapa;
import br.senai.viagens.model.Viagem;
import br.senai.viagens.repository.EtapaRepository;
import br.senai.viagens.repository.ViagemRepository;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class EtapaService {
    private final EtapaRepository etapas;
    private final ViagemRepository viagens;
    private final ModelMapper modelMapper;

    public EtapaService(EtapaRepository etapas, ViagemRepository viagens, ModelMapper modelMapper) {
        this.etapas=etapas;
        this.viagens=viagens;
        this.modelMapper=modelMapper;
    }

    public EtapaResponse criar(Integer idViagem, EtapaRequest request) {
        Viagem viagem=obterViagem(idViagem);
        validar(request, viagem, null);
        Etapa etapa=modelMapper.map(request,Etapa.class);
        etapa.associarAViagem(idViagem);
        normalizar(etapa);
        return resposta(etapas.save(etapa));
    }

    @Transactional(readOnly=true)
    public List<EtapaResponse> listar(Integer idViagem) {
        obterViagem(idViagem);
        return etapas.findByViagemIdOrderByDataChegadaAsc(idViagem).stream().map(this::resposta).toList();
    }

    @Transactional(readOnly=true)
    public EtapaResponse buscar(Integer idViagem, Integer idEtapa) {
        obterViagem(idViagem);
        return resposta(obterEtapa(idViagem,idEtapa));
    }

    public EtapaResponse atualizar(Integer idViagem, Integer idEtapa, EtapaRequest request) {
        Viagem viagem=obterViagem(idViagem);
        Etapa etapa=obterEtapa(idViagem,idEtapa);
        validar(request, viagem, idEtapa);
        modelMapper.map(request,etapa);
        normalizar(etapa);
        return resposta(etapas.save(etapa));
    }

    public void excluir(Integer idViagem, Integer idEtapa) {
        obterViagem(idViagem);
        etapas.delete(obterEtapa(idViagem,idEtapa));
    }

    private void validar(EtapaRequest request, Viagem viagem, Integer ignorarId) {
        if (request.dataSaida().isBefore(request.dataChegada()))
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "dataSaida deve ser igual ou posterior a dataChegada.");
        if (request.dataChegada().isBefore(viagem.getDataInicio()) || request.dataSaida().isAfter(viagem.getDataRetorno()))
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "A etapa deve estar dentro do período da viagem.");
        if (etapas.contarSobreposicoes(viagem.getId(), ignorarId, request.dataChegada(), request.dataSaida()) > 0)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A etapa conflita com outra etapa desta viagem.");
    }

    private Viagem obterViagem(Integer id) {
        return viagens.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Viagem não encontrada."));
    }
    private Etapa obterEtapa(Integer viagemId, Integer etapaId) {
        return etapas.findById(etapaId).filter(e -> e.getViagemId().equals(viagemId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Etapa não encontrada nesta viagem."));
    }
    private String normalizarUf(String uf) { return uf.toUpperCase(Locale.ROOT); }
    private void normalizar(Etapa etapa) {
        etapa.atualizar(etapa.getDataChegada(), etapa.getDataSaida(), etapa.getMotivo().trim(),
                etapa.getLocal().trim(), etapa.getCidade().trim(), normalizarUf(etapa.getUf()));
    }
    private EtapaResponse resposta(Etapa e) { return modelMapper.map(e, EtapaResponse.class); }
}
