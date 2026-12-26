package com.fiorella.jobtrack.service;

import com.fiorella.jobtrack.dto.OfertaRequest;
import com.fiorella.jobtrack.dto.OfertaResponse;
import com.fiorella.jobtrack.exception.PeticionInvalidaException;
import com.fiorella.jobtrack.exception.RecursoNoEncontradoException;
import com.fiorella.jobtrack.model.Empresa;
import com.fiorella.jobtrack.model.EstadoOferta;
import com.fiorella.jobtrack.model.Oferta;
import com.fiorella.jobtrack.model.Tecnologia;
import com.fiorella.jobtrack.repository.EmpresaRepository;
import com.fiorella.jobtrack.repository.OfertaRepository;
import com.fiorella.jobtrack.repository.TecnologiaRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OfertaService {

    private final OfertaRepository ofertas;
    private final EmpresaRepository empresas;
    private final TecnologiaRepository tecnologias;

    public OfertaService(OfertaRepository ofertas, EmpresaRepository empresas,
                         TecnologiaRepository tecnologias) {
        this.ofertas = ofertas;
        this.empresas = empresas;
        this.tecnologias = tecnologias;
    }

    @Transactional(readOnly = true)
    public List<OfertaResponse> listar(EstadoOferta estado, Long empresaId) {
        return ofertas.buscar(estado, empresaId).stream().map(OfertaResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public OfertaResponse obtener(Long id) {
        return OfertaResponse.desde(buscar(id));
    }

    @Transactional
    public OfertaResponse crear(OfertaRequest req) {
        Oferta o = new Oferta();
        aplicar(req, o);
        return OfertaResponse.desde(ofertas.save(o));
    }

    @Transactional
    public OfertaResponse actualizar(Long id, OfertaRequest req) {
        Oferta o = buscar(id);
        aplicar(req, o);
        return OfertaResponse.desde(ofertas.save(o));
    }

    @Transactional
    public void borrar(Long id) {
        ofertas.delete(buscar(id));
    }

    private Oferta buscar(Long id) {
        return ofertas.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Oferta " + id + " no encontrada"));
    }

    private void aplicar(OfertaRequest req, Oferta o) {
        if (req.salarioMin() != null && req.salarioMax() != null
                && req.salarioMax() < req.salarioMin()) {
            throw new PeticionInvalidaException("salarioMax no puede ser menor que salarioMin");
        }
        Empresa empresa = empresas.findById(req.empresaId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Empresa " + req.empresaId() + " no encontrada"));

        Set<Tecnologia> techs = new HashSet<>();
        if (req.tecnologiaIds() != null && !req.tecnologiaIds().isEmpty()) {
            List<Tecnologia> encontradas = tecnologias.findAllById(req.tecnologiaIds());
            if (encontradas.size() != req.tecnologiaIds().size()) {
                throw new RecursoNoEncontradoException("Alguna de las tecnologías indicadas no existe");
            }
            techs.addAll(encontradas);
        }

        o.setTitulo(req.titulo());
        o.setSalarioMin(req.salarioMin());
        o.setSalarioMax(req.salarioMax());
        o.setFechaPublicacion(req.fechaPublicacion());
        if (req.estado() != null) {
            o.setEstado(req.estado());
        }
        o.setEmpresa(empresa);
        o.getTecnologias().clear();
        o.getTecnologias().addAll(techs);
    }
}
