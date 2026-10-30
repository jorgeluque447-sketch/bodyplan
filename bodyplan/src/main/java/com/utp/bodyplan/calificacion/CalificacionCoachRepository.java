package com.utp.bodyplan.calificacion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CalificacionCoachRepository extends JpaRepository<CalificacionCoach, Long> {

    Optional<CalificacionCoach> findFirstByIdClienteOrderByFechaDesc(Long idCliente);

    @Query("select avg(c.puntaje) from CalificacionCoach c where c.idCoach = :idCoach")
    Double promedioDe(@Param("idCoach") Long idCoach);

    long countByIdCoach(Long idCoach);
}