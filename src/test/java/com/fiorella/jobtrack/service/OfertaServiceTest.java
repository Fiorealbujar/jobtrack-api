package com.fiorella.jobtrack.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.fiorella.jobtrack.dto.OfertaRequest;
import com.fiorella.jobtrack.dto.OfertaResponse;
import com.fiorella.jobtrack.dto.TecnologiaResponse;
import com.fiorella.jobtrack.exception.PeticionInvalidaException;
import com.fiorella.jobtrack.exception.RecursoNoEncontradoException;
import com.fiorella.jobtrack.model.Empresa;
import com.fiorella.jobtrack.model.EstadoOferta;
import com.fiorella.jobtrack.model.Oferta;
import com.fiorella.jobtrack.model.Tecnologia;
import com.fiorella.jobtrack.repository.EmpresaRepository;
import com.fiorella.jobtrack.repository.OfertaRepository;
import com.fiorella.jobtrack.repository.TecnologiaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OfertaServiceTest {

    @Mock
    private OfertaRepository ofertas;

    @Mock
    private EmpresaRepository empresas;

    @Mock
    private TecnologiaRepository tecnologias;

    @InjectMocks
    private OfertaService service;

    @Test
    void salarioMaximoMenorQueMinimoLanzaPeticionInvalida() {
        OfertaRequest req = new OfertaRequest("Backend", 30000, 20000, null, null, 2L, null);

        assertThatThrownBy(() -> service.crear(req))
                .isInstanceOf(PeticionInvalidaException.class)
                .hasMessageContaining("salarioMax");

        verifyNoInteractions(ofertas, empresas, tecnologias);
    }

    @Test
    void empresaInexistenteLanzaNoEncontradoYNoGuarda() {
        when(empresas.findById(999L)).thenReturn(Optional.empty());
        OfertaRequest req = new OfertaRequest("Backend", null, null, null, null, 999L, null);

        assertThatThrownBy(() -> service.crear(req))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("999");

        verify(ofertas, never()).save(any());
    }

    @Test
    void tecnologiaInexistenteLanzaNoEncontradoYNoGuarda() {
        Set<Long> ids = Set.of(1L, 999L);
        when(empresas.findById(2L)).thenReturn(Optional.of(new Empresa()));
        when(tecnologias.findAllById(ids)).thenReturn(List.of(new Tecnologia()));
        OfertaRequest req = new OfertaRequest("Backend", null, null, null, null, 2L, ids);

        assertThatThrownBy(() -> service.crear(req))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("tecnologías");

        verify(ofertas, never()).save(any());
    }

    @Test
    void crearSinEstadoUsaGuardada() {
        Empresa acme = new Empresa();
        acme.setNombre("Acme");
        when(empresas.findById(2L)).thenReturn(Optional.of(acme));
        when(ofertas.save(any(Oferta.class))).thenAnswer(inv -> inv.getArgument(0));
        OfertaRequest req = new OfertaRequest(
                "Backend Java", 20000, 26000, LocalDate.of(2026, 12, 20), null, 2L, null);

        OfertaResponse respuesta = service.crear(req);

        assertThat(respuesta.estado()).isEqualTo(EstadoOferta.GUARDADA);
        assertThat(respuesta.empresa().nombre()).isEqualTo("Acme");
        assertThat(respuesta.tecnologias()).isEmpty();
    }

    @Test
    void lasTecnologiasSeDevuelvenOrdenadasPorNombre() {
        Tecnologia java = new Tecnologia();
        java.setNombre("Java");
        Tecnologia docker = new Tecnologia();
        docker.setNombre("Docker");
        Set<Long> ids = Set.of(1L, 2L);
        when(empresas.findById(2L)).thenReturn(Optional.of(new Empresa()));
        when(tecnologias.findAllById(ids)).thenReturn(List.of(java, docker));
        when(ofertas.save(any(Oferta.class))).thenAnswer(inv -> inv.getArgument(0));
        OfertaRequest req = new OfertaRequest("Backend", null, null, null, null, 2L, ids);

        OfertaResponse respuesta = service.crear(req);

        assertThat(respuesta.tecnologias())
                .extracting(TecnologiaResponse::nombre)
                .containsExactly("Docker", "Java");
    }
}
