package com.utp.bodyplan.rutina;

public record EjercicioEnRutinaResponse(
        Long idEjercicio, String nombre, String grupoMuscular, String fotoUrl,
        Integer orden, Integer series, String repeticiones, Integer descansoSegundos) {
}