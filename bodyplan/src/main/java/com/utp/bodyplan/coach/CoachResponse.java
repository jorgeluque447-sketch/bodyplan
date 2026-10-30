package com.utp.bodyplan.coach;

import com.utp.bodyplan.usuario.Persona;
import com.utp.bodyplan.usuario.Usuario;

import java.math.BigDecimal;

public record CoachResponse(
        Long id,
        String nombre,
        String apePaterno,
        String apeMaterno,
        String dni,
        String telefono,
        String correo,
        boolean activo,
        BigDecimal sueldo,
        String especialidad,
        String horario) {

    public static CoachResponse de(Usuario u, CoachDetalle d) {
        Persona p = u.getPersona();
        return new CoachResponse(
                u.getId(), p.getNombre(), p.getApePaterno(), p.getApeMaterno(),
                p.getDni(), p.getTelefono(), u.getCorreo(), u.isEstado(),
                d == null ? null : d.getSueldo(),
                d == null ? null : d.getEspecialidad(),
                d == null ? null : d.getHorario());
    }
}