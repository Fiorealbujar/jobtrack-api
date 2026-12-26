package com.fiorella.jobtrack.controller;

import com.fiorella.jobtrack.dto.OfertaRequest;
import com.fiorella.jobtrack.dto.OfertaResponse;
import com.fiorella.jobtrack.model.EstadoOferta;
import com.fiorella.jobtrack.service.OfertaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ofertas")
public class OfertaController {

    private final OfertaService service;

    public OfertaController(OfertaService service) {
        this.service = service;
    }

    @GetMapping
    public List<OfertaResponse> listar(@RequestParam(required = false) EstadoOferta estado,
                                       @RequestParam(required = false) Long empresaId) {
        return service.listar(estado, empresaId);
    }

    @GetMapping("/{id}")
    public OfertaResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    public ResponseEntity<OfertaResponse> crear(@Valid @RequestBody OfertaRequest req) {
        OfertaResponse creada = service.crear(req);
        return ResponseEntity.created(URI.create("/api/ofertas/" + creada.id())).body(creada);
    }

    @PutMapping("/{id}")
    public OfertaResponse actualizar(@PathVariable Long id, @Valid @RequestBody OfertaRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable Long id) {
        service.borrar(id);
    }
}
