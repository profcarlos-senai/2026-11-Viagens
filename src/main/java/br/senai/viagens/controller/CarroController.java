package br.senai.viagens.controller;

import br.senai.viagens.dto.CarroRequest;
import br.senai.viagens.dto.CarroResponse;
import br.senai.viagens.model.Combustivel;
import br.senai.viagens.service.CarroService;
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
import java.util.List;

@RestController
@RequestMapping("/api/carros")
public class CarroController {
    private final CarroService service;
    public CarroController(CarroService service) { this.service=service; }

    @PostMapping public ResponseEntity<CarroResponse> criar(@Valid @RequestBody CarroRequest request) {
        var criado=service.criar(request);
        URI location=ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(location).body(criado);
    }
    @GetMapping public Page<CarroResponse> listar(@RequestParam(required=false) Integer idUnidade,
            @RequestParam(required=false) Combustivel combustivel, @PageableDefault(size=20, sort="placa") Pageable pageable) {
        return service.listar(idUnidade,combustivel,pageable);
    }
    @GetMapping("/disponiveis") public List<CarroResponse> disponiveis(
            @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) OffsetDateTime inicio,
            @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fim) {
        return service.listarDisponiveis(inicio,fim);
    }
    @GetMapping("/{id}") public CarroResponse buscar(@PathVariable Integer id) { return service.buscarPorId(id); }
    @PutMapping("/{id}") public CarroResponse atualizar(@PathVariable Integer id,@Valid @RequestBody CarroRequest request) { return service.atualizar(id,request); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> excluir(@PathVariable Integer id) { service.excluir(id);return ResponseEntity.noContent().build(); }
}
