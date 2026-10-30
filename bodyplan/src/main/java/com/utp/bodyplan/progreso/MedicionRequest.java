package com.utp.bodyplan.progreso;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record MedicionRequest(
        @NotNull(message = "El peso es obligatorio")
        @DecimalMin(value = "1", message = "El peso no es válido")
        BigDecimal peso,

        BigDecimal cintura,
        BigDecimal pecho,
        BigDecimal brazo,

        @Size(max = 255, message = "La observación es muy larga")
        String observaciones) {
}