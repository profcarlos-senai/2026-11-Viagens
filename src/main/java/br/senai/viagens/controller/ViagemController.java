package br.senai.viagens.controller;

import br.senai.viagens.dto.ViagemCompletaResponse;
import br.senai.viagens.dto.ViagemRequest;
import br.senai.viagens.dto.ViagemResponse;
import br.senai.viagens.service.ViagemService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.time.OffsetDateTime;

@RestController
@RequestMapping("/api/viagens")
public class ViagemController {
    private final ViagemService service;
    public ViagemController(ViagemService service) { this.service=service; }

    @PostMapping public ResponseEntity<ViagemResponse> criar(@Valid @RequestBody ViagemRequest request) {
        var criada=service.criar(request);
        URI location=ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(location).body(criada);
    }
    @GetMapping public Page<ViagemResponse> listar(@RequestParam(required=false) Integer idMotorista,
            @RequestParam(required=false) Integer idCarro,@RequestParam(required=false) Integer idUnidade,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) OffsetDateTime de,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) OffsetDateTime ate,
            @PageableDefault(size=20,sort="dataInicio") Pageable pageable) {
        return service.listar(idMotorista,idCarro,idUnidade,de,ate,pageable);
    }
    @GetMapping("/{id}/completa") public ViagemCompletaResponse completa(@PathVariable Integer id) { return service.buscarCompleta(id); }
    @GetMapping("/{id}") public ViagemResponse buscar(@PathVariable Integer id) { return service.buscar(id); }
    @PutMapping("/{id}") public ViagemResponse atualizar(@PathVariable Integer id,@Valid @RequestBody ViagemRequest request) { return service.atualizar(id,request); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> excluir(@PathVariable Integer id) { service.excluir(id);return ResponseEntity.noContent().build(); }
}
