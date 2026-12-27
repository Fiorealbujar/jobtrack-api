package com.fiorella.jobtrack.service;

import com.fiorella.jobtrack.dto.EmpresaConteo;
import com.fiorella.jobtrack.dto.EstadisticasResumen;
import com.fiorella.jobtrack.dto.EstadoConteo;
import com.fiorella.jobtrack.dto.TecnologiaDemanda;
import com.fiorella.jobtrack.dto.TecnologiaSalario;
import com.fiorella.jobtrack.model.EstadoOferta;
import com.fiorella.jobtrack.repository.EmpresaRepository;
import com.fiorella.jobtrack.repository.OfertaRepository;
import com.fiorella.jobtrack.repository.TecnologiaRepository;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EstadisticasService {

    private static final int LIMITE_MAXIMO = 50;

    private final OfertaRepository ofertas;
    private final EmpresaRepository empresas;
    private final TecnologiaRepository tecnologias;

    public EstadisticasService(OfertaRepository ofertas, EmpresaRepository empresas,
                               TecnologiaRepository tecnologias) {
        this.ofertas = ofertas;
        this.empresas = empresas;
        this.tecnologias = tecnologias;
    }

    @Transactional(readOnly = true)
    public EstadisticasResumen resumen() {
        // Todos los estados aparecen, aunque no tengan ofertas (valen 0).
        Map<EstadoOferta, Long> porEstado = new EnumMap<>(EstadoOferta.class);
        for (EstadoOferta estado : EstadoOferta.values()) {
            porEstado.put(estado, 0L);
        }
        for (EstadoConteo c : ofertas.contarPorEstado()) {
            porEstado.put(c.estado(), c.total());
        }
        return new EstadisticasResumen(
                ofertas.count(),
                empresas.count(),
                tecnologias.count(),
                redondear(ofertas.salarioMedioGlobal()),
                porEstado);
    }

    @Transactional(readOnly = true)
    public List<TecnologiaDemanda> tecnologiasMasDemandadas(int limite) {
        int n = Math.min(Math.max(limite, 1), LIMITE_MAXIMO);
        return ofertas.tecnologiasMasDemandadas(PageRequest.of(0, n));
    }

    @Transactional(readOnly = true)
    public List<TecnologiaSalario> salarioPorTecnologia() {
        return ofertas.salarioMedioPorTecnologia().stream()
                .map(t -> new TecnologiaSalario(t.tecnologia(), redondear(t.salarioMedio()), t.ofertas()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EmpresaConteo> ofertasPorEmpresa() {
        return ofertas.ofertasPorEmpresa();
    }

    private Double redondear(Double valor) {
        return valor == null ? null : Math.round(valor * 100.0) / 100.0;
    }
}
