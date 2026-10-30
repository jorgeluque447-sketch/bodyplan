package com.utp.bodyplan.rutina;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RutinaEjercicioRepository extends JpaRepository<RutinaEjercicio, Long> {
    List<RutinaEjercicio> findByRutinaIdOrderByOrden(Long idRutina);
    void deleteByRutinaId(Long idRutina);
}