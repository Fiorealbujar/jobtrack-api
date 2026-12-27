package com.fiorella.jobtrack.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fiorella.jobtrack.dto.EmpresaRequest;
import com.fiorella.jobtrack.dto.EmpresaResponse;
import com.fiorella.jobtrack.exception.ConflictoException;
import com.fiorella.jobtrack.exception.RecursoNoEncontradoException;
import com.fiorella.jobtrack.model.Empresa;
import com.fiorella.jobtrack.repository.EmpresaRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmpresaServiceTest {

    @Mock
    private EmpresaRepository repo;

    @InjectMocks
    private EmpresaService service;

    @Test
    void crearGuardaLaEmpresaYDevuelveSusDatos() {
        when(repo.existsByNombreIgnoreCase("Acme")).thenReturn(false);
        when(repo.save(any(Empresa.class))).thenAnswer(inv -> inv.getArgument(0));

        EmpresaResponse respuesta = service.crear(new EmpresaRequest("Acme", "Barcelona", null));

        assertThat(respuesta.nombre()).isEqualTo("Acme");
        assertThat(respuesta.ciudad()).isEqualTo("Barcelona");
        verify(repo).save(any(Empresa.class));
    }

    @Test
    void crearConNombreRepetidoLanzaConflictoYNoGuarda() {
        when(repo.existsByNombreIgnoreCase("Acme")).thenReturn(true);

        assertThatThrownBy(() -> service.crear(new EmpresaRequest("Acme", null, null)))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("Acme");

        verify(repo, never()).save(any());
    }

    @Test
    void obtenerInexistenteLanzaNoEncontrado() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("99");
    }

    @Test
    void borrarInexistenteNoBorraNada() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.borrar(99L))
                .isInstanceOf(RecursoNoEncontradoException.class);

        verify(repo, never()).delete(any());
    }
}
