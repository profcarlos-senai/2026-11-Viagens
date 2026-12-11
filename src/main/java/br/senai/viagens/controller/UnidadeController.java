package br.senai.viagens.controller;

import br.senai.viagens.dto.UnidadeRequest;
import br.senai.viagens.dto.UnidadeResponse;
import br.senai.viagens.service.UnidadeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/unidades")
public class UnidadeController {
    private final UnidadeService service;

    public UnidadeController(UnidadeService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<UnidadeResponse> criar(@Valid @RequestBody UnidadeRequest request) {
        UnidadeResponse criada = service.criar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(criada.getId()).toUri();
        return ResponseEntity.created(location).body(criada);
    }

    @GetMapping
    public Page<UnidadeResponse> listar(@RequestParam(required = false) String uf,
                                        @PageableDefault(size = 20, sort = "cidade") Pageable pageable) {
        return service.listar(uf, pageable);
    }

    @GetMapping("/{id}")
    public UnidadeResponse buscarPorId(@PathVariable Integer id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public UnidadeResponse atualizar(@PathVariable Integer id, @Valid @RequestBody UnidadeRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
