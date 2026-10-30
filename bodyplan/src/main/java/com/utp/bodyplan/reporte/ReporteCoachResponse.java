package com.utp.bodyplan.reporte;

import java.math.BigDecimal;

public record ReporteCoachResponse(
        Long idCoach,
        String nombre,
        int clientes,
        int conProgreso,
        BigDecimal porcentajeCumplimiento,
        Double calificacionPromedio,
        int inactivos,
        BigDecimal puntaje) {
}