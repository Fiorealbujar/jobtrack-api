package com.fiorella.jobtrack.api;

import com.fiorella.jobtrack.model.Empresa;
import com.fiorella.jobtrack.model.EstadoOferta;
import com.fiorella.jobtrack.model.Oferta;
import com.fiorella.jobtrack.model.Tecnologia;
import com.fiorella.jobtrack.repository.EmpresaRepository;
import com.fiorella.jobtrack.repository.OfertaRepository;
import com.fiorella.jobtrack.repository.TecnologiaRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Base de los tests de integración: arranca la aplicación completa contra la base
 * de pruebas (jobtrack_test) y vacía las tablas antes de cada test.
 */
@SpringBootTest
@AutoConfigureMockMvc
abstract class IntegracionBase {

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected EmpresaRepository empresas;

    @Autowired
    protected TecnologiaRepository tecnologias;

    @Autowired
    protected OfertaRepository ofertas;

    @BeforeEach
    void limpiarBaseDeDatos() {
        ofertas.deleteAll();
        empresas.deleteAll();
        tecnologias.deleteAll();
    }

    protected Empresa crearEmpresa(String nombre) {
        Empresa e = new Empresa();
        e.setNombre(nombre);
        return empresas.save(e);
    }

    protected Tecnologia crearTecnologia(String nombre) {
        Tecnologia t = new Tecnologia();
        t.setNombre(nombre);
        return tecnologias.save(t);
    }

    protected Oferta crearOferta(String titulo, Integer salarioMin, Integer salarioMax,
                                 EstadoOferta estado, Empresa empresa, Tecnologia... techs) {
        Oferta o = new Oferta();
        o.setTitulo(titulo);
        o.setSalarioMin(salarioMin);
        o.setSalarioMax(salarioMax);
        o.setEstado(estado);
        o.setEmpresa(empresa);
        o.getTecnologias().addAll(List.of(techs));
        return ofertas.save(o);
    }
}
