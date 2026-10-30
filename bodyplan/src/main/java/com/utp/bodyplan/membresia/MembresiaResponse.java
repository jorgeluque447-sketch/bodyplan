package com.utp.bodyplan.membresia;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MembresiaResponse(
        Long idUsuario,
        String clienteNombre,
        String plan,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        BigDecimal precioPagado,
        BigDecimal descuentoPorcentaje,
        String beneficio,
        String medioPago,
        String estado,
        long diasRestantes) {
}