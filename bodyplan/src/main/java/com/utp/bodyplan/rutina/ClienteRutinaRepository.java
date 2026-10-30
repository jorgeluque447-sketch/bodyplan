package com.utp.bodyplan.rutina;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClienteRutinaRepository extends JpaRepository<ClienteRutina, Long> {

    Optional<ClienteRutina> findByIdUsuarioAndActivaTrue(Long idUsuario);

    @Modifying
    @Query("update ClienteRutina c set c.activa = false where c.idUsuario = :idUsuario and c.activa = true")
    void desactivarActual(@Param("idUsuario") Long idUsuario);

        List<ClienteRutina> findByActivaTrue();
}