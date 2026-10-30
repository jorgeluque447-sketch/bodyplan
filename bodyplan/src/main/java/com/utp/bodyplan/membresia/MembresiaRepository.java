package com.utp.bodyplan.membresia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MembresiaRepository extends JpaRepository<Membresia, Long> {

    List<Membresia> findByIdUsuarioOrderByFechaFinDesc(Long idUsuario);

    @Query("""
        select m from Membresia m
        where m.idUsuario = :idUsuario
        order by m.fechaFin desc limit 1
        """)
    Optional<Membresia> buscarVigente(@Param("idUsuario") Long idUsuario);
}