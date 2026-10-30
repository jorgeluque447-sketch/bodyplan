package com.utp.bodyplan.progreso;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface SesionEntrenamientoRepository extends JpaRepository<SesionEntrenamiento, Long> {
    List<SesionEntrenamiento> findByIdUsuarioOrderByFechaDesc(Long idUsuario);
    long countByIdUsuarioAndFechaBetween(Long idUsuario, LocalDate desde, LocalDate hasta);
}