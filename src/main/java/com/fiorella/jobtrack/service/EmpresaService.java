package com.fiorella.jobtrack.service;

import com.fiorella.jobtrack.dto.EmpresaRequest;
import com.fiorella.jobtrack.dto.EmpresaResponse;
import com.fiorella.jobtrack.exception.ConflictoException;
import com.fiorella.jobtrack.exception.RecursoNoEncontradoException;
import com.fiorella.jobtrack.model.Empresa;
import com.fiorella.jobtrack.repository.EmpresaRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmpresaService {

    private final EmpresaRepository repo;

    public EmpresaService(EmpresaRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<EmpresaResponse> listar() {
        return repo.findAll().stream().map(EmpresaResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public EmpresaResponse obtener(Long id) {
        return EmpresaResponse.desde(buscar(id));
    }

    @Transactional
    public EmpresaResponse crear(EmpresaRequest req) {
        if (repo.existsByNombreIgnoreCase(req.nombre())) {
            throw new ConflictoException("Ya existe una empresa llamada " + req.nombre());
        }
        Empresa e = new Empresa();
        copiar(req, e);
        return EmpresaResponse.desde(repo.save(e));
    }

    @Transactional
    public EmpresaResponse actualizar(Long id, EmpresaRequest req) {
        Empresa e = buscar(id);
        if (repo.existsByNombreIgnoreCaseAndIdNot(req.nombre(), id)) {
            throw new ConflictoException("Ya existe otra empresa llamada " + req.nombre());
        }
        copiar(req, e);
        return EmpresaResponse.desde(repo.save(e));
    }

    @Transactional
    public void borrar(Long id) {
        repo.delete(buscar(id));
    }

    private Empresa buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa " + id + " no encontrada"));
    }

    private void copiar(EmpresaRequest req, Empresa e) {
        e.setNombre(req.nombre());
        e.setCiudad(req.ciudad());
        e.setWeb(req.web());
    }
}