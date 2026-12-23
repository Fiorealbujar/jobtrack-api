package com.fiorella.jobtrack.repository;

import com.fiorella.jobtrack.model.Oferta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OfertaRepository extends JpaRepository<Oferta, Long> {
}