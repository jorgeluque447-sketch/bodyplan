package com.utp.bodyplan.ejercicio;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EjercicioRepository extends JpaRepository<Ejercicio, Long> {

    @Query("""
        select e from Ejercicio e
        where lower(e.nombre) like lower(concat('%', :q, '%'))
           or lower(e.grupoMuscular) like lower(concat('%', :q, '%'))
        """)
    Page<Ejercicio> buscar(@Param("q") String q, Pageable pageable);
}