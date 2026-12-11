package br.senai.viagens.controller;

import br.senai.viagens.dto.CaronaRequest;
import br.senai.viagens.dto.CaronaResponse;
import br.senai.viagens.service.CaronaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/viagens/{idViagem}/caronas")
public class CaronaController {
    private final CaronaService service;

    public CaronaController(CaronaService service) { this.service=service; }

    @PostMapping
    public ResponseEntity<CaronaResponse> adicionar(@PathVariable Integer idViagem, @Valid @RequestBody CaronaRequest request) {
        CaronaResponse criada=service.adicionar(idViagem, request);
        URI location=ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(criada.getId()).toUri();
        return ResponseEntity.created(location).body(criada);
    }

    @GetMapping
    public List<CaronaResponse> listar(@PathVariable Integer idViagem) { return service.listar(idViagem); }

    @DeleteMapping("/{idCarona}")
    public ResponseEntity<Void> remover(@PathVariable Integer idViagem, @PathVariable Integer idCarona) {
        service.remover(idViagem, idCarona);
        return ResponseEntity.noContent().build();
    }
}
