package com.fiorella.jobtrack.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fiorella.jobtrack.model.Empresa;
import com.fiorella.jobtrack.model.EstadoOferta;
import com.fiorella.jobtrack.model.Tecnologia;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EstadisticasApiTest extends IntegracionBase {

    // Datos: O1 (Acme, 20000-30000, APLICADA, Java+Docker), O2 (Acme, 30000-40000, GUARDADA, Java)
    // y O3 (Beta, sin salario, GUARDADA, Java).
    @BeforeEach
    void cargarDatos() {
        Empresa acme = crearEmpresa("Acme");
        Empresa beta = crearEmpresa("Beta");
        Tecnologia tJava = crearTecnologia("Java");
        Tecnologia tDocker = crearTecnologia("Docker");
        crearOferta("O1", 20000, 30000, EstadoOferta.APLICADA, acme, tJava, tDocker);
        crearOferta("O2", 30000, 40000, EstadoOferta.GUARDADA, acme, tJava);
        crearOferta("O3", null, null, EstadoOferta.GUARDADA, beta, tJava);
    }

    @Test
    void resumenDevuelveTotalesSalarioMedioYEstados() throws Exception {
        mvc.perform(get("/api/estadisticas/resumen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalOfertas").value(3))
                .andExpect(jsonPath("$.totalEmpresas").value(2))
                .andExpect(jsonPath("$.totalTecnologias").value(2))
                .andExpect(jsonPath("$.salarioMedio").value(30000.0))
                .andExpect(jsonPath("$.ofertasPorEstado.GUARDADA").value(2))
                .andExpect(jsonPath("$.ofertasPorEstado.APLICADA").value(1))
                .andExpect(jsonPath("$.ofertasPorEstado.ACEPTADA").value(0));
    }

    @Test
    void demandaOrdenaLasTecnologiasPorNumeroDeOfertas() throws Exception {
        mvc.perform(get("/api/estadisticas/tecnologias/demanda"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tecnologia").value("Java"))
                .andExpect(jsonPath("$[0].ofertas").value(3))
                .andExpect(jsonPath("$[1].tecnologia").value("Docker"))
                .andExpect(jsonPath("$[1].ofertas").value(1));
    }

    @Test
    void elSalarioMedioIgnoraLasOfertasSinSalario() throws Exception {
        mvc.perform(get("/api/estadisticas/tecnologias/salario"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tecnologia").value("Java"))
                .andExpect(jsonPath("$[0].salarioMedio").value(30000.0))
                .andExpect(jsonPath("$[0].ofertas").value(2))
                .andExpect(jsonPath("$[1].tecnologia").value("Docker"))
                .andExpect(jsonPath("$[1].salarioMedio").value(25000.0))
                .andExpect(jsonPath("$[1].ofertas").value(1));
    }

    @Test
    void ofertasPorEmpresaOrdenaDeMayorAMenor() throws Exception {
        mvc.perform(get("/api/estadisticas/empresas/ofertas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].empresa").value("Acme"))
                .andExpect(jsonPath("$[0].ofertas").value(2))
                .andExpect(jsonPath("$[1].empresa").value("Beta"))
                .andExpect(jsonPath("$[1].ofertas").value(1));
    }

    @Test
    void elLimiteReduceElNumeroDeResultados() throws Exception {
        mvc.perform(get("/api/estadisticas/tecnologias/demanda").param("limite", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void unLimiteNoNumericoDevuelve400() throws Exception {
        mvc.perform(get("/api/estadisticas/tecnologias/demanda").param("limite", "abc"))
                .andExpect(status().isBadRequest());
    }
}
