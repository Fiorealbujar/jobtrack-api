package com.fiorella.jobtrack.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fiorella.jobtrack.dto.EstadisticasResumen;
import com.fiorella.jobtrack.dto.EstadoConteo;
import com.fiorella.jobtrack.model.EstadoOferta;
import com.fiorella.jobtrack.repository.EmpresaRepository;
import com.fiorella.jobtrack.repository.OfertaRepository;
import com.fiorella.jobtrack.repository.TecnologiaRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class EstadisticasServiceTest {

    @Mock
    private OfertaRepository ofertas;

    @Mock
    private EmpresaRepository empresas;

    @Mock
    private TecnologiaRepository tecnologias;

    @InjectMocks
    private EstadisticasService service;

    @Test
    void resumenRellenaConCeroLosEstadosSinOfertasYRedondeaElSalario() {
        when(ofertas.contarPorEstado()).thenReturn(List.of(new EstadoConteo(EstadoOferta.APLICADA, 3L)));
        when(ofertas.salarioMedioGlobal()).thenReturn(25214.285714);
        when(ofertas.count()).thenReturn(3L);
        when(empresas.count()).thenReturn(2L);
        when(tecnologias.count()).thenReturn(5L);

        EstadisticasResumen resumen = service.resumen();

        assertThat(resumen.ofertasPorEstado()).hasSize(EstadoOferta.values().length);
        assertThat(resumen.ofertasPorEstado().get(EstadoOferta.APLICADA)).isEqualTo(3L);
        assertThat(resumen.ofertasPorEstado().get(EstadoOferta.ACEPTADA)).isZero();
        assertThat(resumen.salarioMedio()).isEqualTo(25214.29);
        assertThat(resumen.totalOfertas()).isEqualTo(3);
        assertThat(resumen.totalEmpresas()).isEqualTo(2);
        assertThat(resumen.totalTecnologias()).isEqualTo(5);
    }

    @Test
    void resumenSinOfertasDevuelveSalarioNuloYTodosLosEstadosACero() {
        when(ofertas.salarioMedioGlobal()).thenReturn(null);

        EstadisticasResumen resumen = service.resumen();

        assertThat(resumen.salarioMedio()).isNull();
        assertThat(resumen.ofertasPorEstado().values()).containsOnly(0L);
    }

    @Test
    void elLimiteDeDemandaSeAjustaEntre1Y50() {
        when(ofertas.tecnologiasMasDemandadas(any(Pageable.class))).thenReturn(List.of());

        service.tecnologiasMasDemandadas(1000);
        service.tecnologiasMasDemandadas(0);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(ofertas, times(2)).tecnologiasMasDemandadas(captor.capture());
        assertThat(captor.getAllValues())
                .extracting(Pageable::getPageSize)
                .containsExactly(50, 1);
    }
}
