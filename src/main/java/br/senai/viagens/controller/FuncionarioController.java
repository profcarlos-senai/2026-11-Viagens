package br.senai.viagens.controller;

import br.senai.viagens.dto.FuncionarioRequest;
import br.senai.viagens.dto.FuncionarioResponse;
import br.senai.viagens.service.FuncionarioService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;

@RestController
@RequestMapping("/api/funcionarios")
public class FuncionarioController {
    private final FuncionarioService service;
    public FuncionarioController(FuncionarioService service) { this.service=service; }

    @PostMapping public ResponseEntity<FuncionarioResponse> criar(@Valid @RequestBody FuncionarioRequest request) {
        var criado=service.criar(request);
        URI location=ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(location).body(criado);
    }
    @GetMapping public Page<FuncionarioResponse> listar(@RequestParam(required=false) Integer idUnidade,
            @RequestParam(required=false) String nome, @PageableDefault(size=20, sort="nome") Pageable pageable) {
        return service.listar(idUnidade,nome,pageable);
    }
    @GetMapping("/{id}") public FuncionarioResponse buscar(@PathVariable Integer id) { return service.buscarPorId(id); }
    @PutMapping("/{id}") public FuncionarioResponse atualizar(@PathVariable Integer id,@Valid @RequestBody FuncionarioRequest request) { return service.atualizar(id,request); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> excluir(@PathVariable Integer id) { service.excluir(id);return ResponseEntity.noContent().build(); }
}
