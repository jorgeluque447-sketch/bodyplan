package com.utp.bodyplan.usuario;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCorreo(String correo);
    boolean existsByCorreo(String correo);
    boolean existsByCorreoAndIdNot(String correo, Long id);

    @Query("""
        select u from Usuario u
        where u.perfil.codigo = 'ENTRENADOR'
          and (lower(u.persona.nombre) like lower(concat('%', :q, '%'))
            or lower(u.persona.apePaterno) like lower(concat('%', :q, '%'))
            or u.persona.dni like concat('%', :q, '%')
            or lower(u.correo) like lower(concat('%', :q, '%')))
        """)
    Page<Usuario> buscarCoaches(@Param("q") String q, Pageable pageable);

    @Query("""
        select u from Usuario u
        where u.perfil.codigo = 'CLIENTE'
          and (lower(u.persona.nombre) like lower(concat('%', :q, '%'))
            or lower(u.persona.apePaterno) like lower(concat('%', :q, '%'))
            or u.persona.dni like concat('%', :q, '%')
            or lower(u.correo) like lower(concat('%', :q, '%')))
        """)
    Page<Usuario> buscarClientes(@Param("q") String q, Pageable pageable);
}