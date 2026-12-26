package com.fiorella.jobtrack.repository;

import com.fiorella.jobtrack.model.EstadoOferta;
import com.fiorella.jobtrack.model.Oferta;
import java.util.List;
import java.util.Optional;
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
}
