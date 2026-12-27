package com.fiorella.jobtrack.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fiorella.jobtrack.model.Empresa;
import com.fiorella.jobtrack.model.EstadoOferta;
import com.fiorella.jobtrack.model.Oferta;
import com.fiorella.jobtrack.model.Tecnologia;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class OfertaApiTest extends IntegracionBase {

    @Test
    void crearOfertaDevuelveEmpresaYTecnologiasOrdenadas() throws Exception {
        Empresa acme = crearEmpresa("Acme");
        Tecnologia tMysql = crearTecnologia("MySQL");
        Tecnologia tJava = crearTecnologia("Java");
        String cuerpo = """
                {"titulo":"Backend Java junior","salarioMin":20000,"salarioMax":26000,
                 "fechaPublicacion":"2026-12-20","empresaId":%d,"tecnologiaIds":[%d,%d]}
                """.formatted(acme.getId(), tMysql.getId(), tJava.getId());

        mvc.perform(post("/api/ofertas").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("GUARDADA"))
                .andExpect(jsonPath("$.fechaPublicacion").value("2026-12-20"))
                .andExpect(jsonPath("$.empresa.nombre").value("Acme"))
                .andExpect(jsonPath("$.tecnologias.length()").value(2))
                .andExpect(jsonPath("$.tecnologias[0].nombre").value("Java"))
                .andExpect(jsonPath("$.tecnologias[1].nombre").value("MySQL"));
    }

    @Test
    void salarioMaximoMenorQueMinimoDevuelve400() throws Exception {
        Empresa acme = crearEmpresa("Acme");
        String cuerpo = """
                {"titulo":"X","salarioMin":30000,"salarioMax":20000,"empresaId":%d}
                """.formatted(acme.getId());

        mvc.perform(post("/api/ofertas").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("salarioMax no puede ser menor que salarioMin"));
    }

    @Test
    void empresaInexistenteDevuelve404() throws Exception {
        mvc.perform(post("/api/ofertas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"X\",\"empresaId\":999999}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void filtrarPorEstadoDevuelveSoloLasQueCoinciden() throws Exception {
        Empresa acme = crearEmpresa("Acme");
        crearOferta("Oferta aplicada", null, null, EstadoOferta.APLICADA, acme);
        crearOferta("Oferta guardada", null, null, EstadoOferta.GUARDADA, acme);

        mvc.perform(get("/api/ofertas").param("estado", "APLICADA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Oferta aplicada"));
    }

    @Test
    void estadoDesconocidoEnLaUrlDevuelve400() throws Exception {
        mvc.perform(get("/api/ofertas").param("estado", "XXX"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void actualizarCambiaElEstadoYQuitaTecnologias() throws Exception {
        Empresa acme = crearEmpresa("Acme");
        Tecnologia tJava = crearTecnologia("Java");
        Tecnologia tMysql = crearTecnologia("MySQL");
        Oferta oferta = crearOferta("Backend", 20000, 26000, EstadoOferta.GUARDADA, acme, tJava, tMysql);
        String cuerpo = """
                {"titulo":"Backend","salarioMin":20000,"salarioMax":26000,"estado":"APLICADA",
                 "empresaId":%d,"tecnologiaIds":[%d]}
                """.formatted(acme.getId(), tJava.getId());

        mvc.perform(put("/api/ofertas/" + oferta.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APLICADA"))
                .andExpect(jsonPath("$.tecnologias.length()").value(1))
                .andExpect(jsonPath("$.tecnologias[0].nombre").value("Java"));
    }

    @Test
    void borrarUnaOfertaDevuelve204YDespuesNoExiste() throws Exception {
        Empresa acme = crearEmpresa("Acme");
        Oferta oferta = crearOferta("Backend", null, null, EstadoOferta.GUARDADA, acme);

        mvc.perform(delete("/api/ofertas/" + oferta.getId()))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/ofertas/" + oferta.getId()))
                .andExpect(status().isNotFound());
    }
}
