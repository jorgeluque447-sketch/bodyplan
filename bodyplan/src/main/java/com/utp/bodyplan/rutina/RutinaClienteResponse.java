package com.utp.bodyplan.rutina;

import java.time.LocalDateTime;
import java.util.List;

public record RutinaClienteResponse(
        Long idRutina, String nombre, LocalDateTime fechaAsignacion,
        List<EjercicioEnRutinaResponse> ejercicios) {
}