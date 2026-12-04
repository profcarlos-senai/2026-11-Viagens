package br.senai.viagens.controller;

import br.senai.viagens.dto.EtapaRequest;
import br.senai.viagens.dto.EtapaResponse;
import br.senai.viagens.service.EtapaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/viagens/{idViagem}/etapas")
public class EtapaController {
    private final EtapaService service;
    public EtapaController(EtapaService service) { this.service=service; }

    @PostMapping
    public ResponseEntity<EtapaResponse> criar(@PathVariable Integer idViagem, @Valid @RequestBody EtapaRequest request) {
        EtapaResponse criada=service.criar(idViagem,request);
        URI location=ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(location).body(criada);
    }

    @GetMapping public List<EtapaResponse> listar(@PathVariable Integer idViagem) { return service.listar(idViagem); }

    @GetMapping("/{id}") public EtapaResponse buscar(@PathVariable Integer idViagem,@PathVariable Integer id) {
        return service.buscar(idViagem,id);
    }

    @PutMapping("/{id}") public EtapaResponse atualizar(@PathVariable Integer idViagem,@PathVariable Integer id,
            @Valid @RequestBody EtapaRequest request) { return service.atualizar(idViagem,id,request); }

    @DeleteMapping("/{id}") public ResponseEntity<Void> excluir(@PathVariable Integer idViagem,@PathVariable Integer id) {
        service.excluir(idViagem,id);
        return ResponseEntity.noContent().build();
    }
}
