package com.utp.bodyplan.progreso;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MedicionResponse(
        Long id, LocalDate fecha, BigDecimal peso, BigDecimal cintura, BigDecimal pecho,
        BigDecimal brazo, String observaciones, String fotoUrl, BigDecimal cambioRespectoAnterior) {
}