package com.utp.bodyplan.progreso;

import java.time.LocalDate;

public record SesionResponse(Long id, String rutina, LocalDate fecha, boolean completada) {
}