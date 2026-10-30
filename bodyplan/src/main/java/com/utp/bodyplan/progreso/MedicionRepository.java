package com.utp.bodyplan.progreso;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MedicionRepository extends JpaRepository<Medicion, Long> {
    List<Medicion> findByIdUsuarioOrderByFechaDesc(Long idUsuario);
    Optional<Medicion> findFirstByIdUsuarioOrderByFechaDesc(Long idUsuario);
}