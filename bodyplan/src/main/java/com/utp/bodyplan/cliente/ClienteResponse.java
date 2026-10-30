package com.utp.bodyplan.cliente;

import com.utp.bodyplan.usuario.Persona;
import com.utp.bodyplan.usuario.Usuario;

import java.math.BigDecimal;

public record ClienteResponse(
        Long id, String nombre, String apePaterno, String apeMaterno, String dni, String telefono,
        String correo, boolean activo, String objetivo, Long idCoach, String coachNombre,
        String horarioTexto, String nutricionTexto, BigDecimal metaPesoKg, BigDecimal metaCinturaCm) {

    public static ClienteResponse de(Usuario u, ClienteDetalle d, String coachNombre) {
        Persona p = u.getPersona();
        return new ClienteResponse(
                u.getId(), p.getNombre(), p.getApePaterno(), p.getApeMaterno(),
                p.getDni(), p.getTelefono(), u.getCorreo(), u.isEstado(),
                d == null ? null : d.getObjetivo(),
                d == null ? null : d.getIdCoach(), coachNombre,
                d == null ? null : d.getHorarioTexto(),
                d == null ? null : d.getNutricionTexto(),
                d == null ? null : d.getMetaPesoKg(),
                d == null ? null : d.getMetaCinturaCm());
    }
}