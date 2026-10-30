package com.utp.bodyplan.rutina;

import java.util.List;

public record RutinaResponse(
        Long id, String nombre, Long idCoach, boolean estado,
        List<EjercicioEnRutinaResponse> ejercicios, int clientesAsignados) {
}