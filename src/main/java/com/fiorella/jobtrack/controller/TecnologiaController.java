package com.fiorella.jobtrack.controller;

import com.fiorella.jobtrack.dto.TecnologiaRequest;
import com.fiorella.jobtrack.dto.TecnologiaResponse;
import com.fiorella.jobtrack.service.TecnologiaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tecnologias")
public class TecnologiaController {

    private final TecnologiaService service;

    public TecnologiaController(TecnologiaService service) {
        this.service = service;
    }

    @GetMapping
    public List<TecnologiaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public TecnologiaResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    public ResponseEntity<TecnologiaResponse> crear(@Valid @RequestBody TecnologiaRequest req) {
        TecnologiaResponse creada = service.crear(req);
        return ResponseEntity.created(URI.create("/api/tecnologias/" + creada.id())).body(creada);
    }

    @PutMapping("/{id}")
    public TecnologiaResponse actualizar(@PathVariable Long id, @Valid @RequestBody TecnologiaRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable Long id) {
        service.borrar(id);
    }
}
