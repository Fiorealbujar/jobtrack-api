package com.fiorella.jobtrack.repository;

import com.fiorella.jobtrack.dto.EmpresaConteo;
import com.fiorella.jobtrack.dto.EstadoConteo;
import com.fiorella.jobtrack.dto.TecnologiaDemanda;
import com.fiorella.jobtrack.dto.TecnologiaSalario;
import com.fiorella.jobtrack.model.EstadoOferta;
import com.fiorella.jobtrack.model.Oferta;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OfertaRepository extends JpaRepository<Oferta, Long> {

    @Override
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    Optional<Oferta> findById(Long id);

    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    @Query("""
            select distinct o from Oferta o
            where (:estado is null or o.estado = :estado)
              and (:empresaId is null or o.empresa.id = :empresaId)
            order by o.id
            """)
    List<Oferta> buscar(@Param("estado") EstadoOferta estado, @Param("empresaId") Long empresaId);

    // ---- Estadísticas ----

    @Query("""
            select new com.fiorella.jobtrack.dto.EstadoConteo(o.estado, count(o))
            from Oferta o
            group by o.estado
            """)
    List<EstadoConteo> contarPorEstado();

    @Query("""
            select new com.fiorella.jobtrack.dto.TecnologiaDemanda(t.nombre, count(o))
            from Oferta o join o.tecnologias t
            group by t.id, t.nombre
            order by count(o) desc, t.nombre
            """)
    List<TecnologiaDemanda> tecnologiasMasDemandadas(Pageable pageable);

    @Query("""
            select new com.fiorella.jobtrack.dto.TecnologiaSalario(
                t.nombre, avg((o.salarioMin + o.salarioMax) / 2.0), count(o))
            from Oferta o join o.tecnologias t
            where o.salarioMin is not null and o.salarioMax is not null
            group by t.id, t.nombre
            order by avg((o.salarioMin + o.salarioMax) / 2.0) desc, t.nombre
            """)
    List<TecnologiaSalario> salarioMedioPorTecnologia();

    @Query("""
            select new com.fiorella.jobtrack.dto.EmpresaConteo(e.nombre, count(o))
            from Oferta o join o.empresa e
            group by e.id, e.nombre
            order by count(o) desc, e.nombre
            """)
    List<EmpresaConteo> ofertasPorEmpresa();

    @Query("""
            select avg((o.salarioMin + o.salarioMax) / 2.0)
            from Oferta o
            where o.salarioMin is not null and o.salarioMax is not null
            """)
    Double salarioMedioGlobal();
}
