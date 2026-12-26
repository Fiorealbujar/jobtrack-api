package com.fiorella.jobtrack.service;

import com.fiorella.jobtrack.dto.TecnologiaRequest;
import com.fiorella.jobtrack.dto.TecnologiaResponse;
import com.fiorella.jobtrack.exception.ConflictoException;
import com.fiorella.jobtrack.exception.RecursoNoEncontradoException;
import com.fiorella.jobtrack.model.Tecnologia;
import com.fiorella.jobtrack.repository.TecnologiaRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TecnologiaService {

    private final TecnologiaRepository repo;

    public TecnologiaService(TecnologiaRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<TecnologiaResponse> listar() {
        return repo.findAll().stream().map(TecnologiaResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public TecnologiaResponse obtener(Long id) {
        return TecnologiaResponse.desde(buscar(id));
    }

    @Transactional
    public TecnologiaResponse crear(TecnologiaRequest req) {
        if (repo.existsByNombreIgnoreCase(req.nombre())) {
            throw new ConflictoException("Ya existe una tecnología llamada " + req.nombre());
        }
        Tecnologia t = new Tecnologia();
        t.setNombre(req.nombre());
        return TecnologiaResponse.desde(repo.save(t));
    }

    @Transactional
    public TecnologiaResponse actualizar(Long id, TecnologiaRequest req) {
        Tecnologia t = buscar(id);
        if (repo.existsByNombreIgnoreCaseAndIdNot(req.nombre(), id)) {
            throw new ConflictoException("Ya existe otra tecnología llamada " + req.nombre());
        }
        t.setNombre(req.nombre());
        return TecnologiaResponse.desde(repo.save(t));
    }

    @Transactional
    public void borrar(Long id) {
        repo.delete(buscar(id));
    }

    private Tecnologia buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Tecnología " + id + " no encontrada"));
    }
}
