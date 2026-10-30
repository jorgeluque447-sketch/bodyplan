package com.utp.bodyplan.membresia;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlanMembresiaRepository extends JpaRepository<PlanMembresia, Long> {
    List<PlanMembresia> findByEstadoTrue();
}