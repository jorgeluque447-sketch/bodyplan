package com.utp.bodyplan.calificacion;

import java.time.LocalDateTime;

public record CalificacionResponse(Long id, Integer puntaje, String comentario, LocalDateTime fecha) {
}