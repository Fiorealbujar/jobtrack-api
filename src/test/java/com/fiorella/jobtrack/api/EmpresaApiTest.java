package com.fiorella.jobtrack.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fiorella.jobtrack.model.Empresa;
import com.fiorella.jobtrack.model.EstadoOferta;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class EmpresaApiTest extends IntegracionBase {

    @Test
    void crearEmpresaDevuelve201ConLocation() throws Exception {
        mvc.perform(post("/api/empresas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Acme\",\"ciudad\":\"Barcelona\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("Acme"))
                .andExpect(jsonPath("$.ciudad").value("Barcelona"));
    }

    @Test
    void nombreVacioDevuelve400ConElDetalleDelCampo() throws Exception {
        mvc.perform(post("/api/empresas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400))
                .andExpect(jsonPath("$.errores.nombre").value("El nombre es obligatorio"));
    }

    @Test
    void nombreRepetidoAunqueCambienLasMayusculasDevuelve409() throws Exception {
        crearEmpresa("Acme");

        mvc.perform(post("/api/empresas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"acme\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void empresaInexistenteDevuelve404() throws Exception {
        mvc.perform(get("/api/empresas/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Empresa 999999 no encontrada"));
    }

    @Test
    void noSePuedeBorrarUnaEmpresaConOfertas() throws Exception {
        Empresa acme = crearEmpresa("Acme");
        crearOferta("Backend", null, null, EstadoOferta.GUARDADA, acme);

        mvc.perform(delete("/api/empresas/" + acme.getId()))
                .andExpect(status().isConflict());

        mvc.perform(get("/api/empresas/" + acme.getId()))
                .andExpect(status().isOk());
    }
}
