package com.utp.bodyplan.rutina;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RutinaRepository extends JpaRepository<Rutina, Long> {
    List<Rutina> findByIdCoachAndEstadoTrue(Long idCoach);
}