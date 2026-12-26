package com.fiorella.jobtrack.controller;

import com.fiorella.jobtrack.dto.EmpresaRequest;
import com.fiorella.jobtrack.dto.EmpresaResponse;
import com.fiorella.jobtrack.service.EmpresaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/empresas")
public class EmpresaController {

    private final EmpresaService service;

    public EmpresaController(EmpresaService service) {
        this.service = service;
    }

    @GetMapping
    public List<EmpresaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public EmpresaResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    public ResponseEntity<EmpresaResponse> crear(@Valid @RequestBody EmpresaRequest req) {
        EmpresaResponse creada = service.crear(req);
        return ResponseEntity.created(URI.create("/api/empresas/" + creada.id())).body(creada);
    }

    @PutMapping("/{id}")
    public EmpresaResponse actualizar(@PathVariable Long id, @Valid @RequestBody EmpresaRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable Long id) {
        service.borrar(id);
    }
}