package com.utp.bodyplan.cliente;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record PlanPersonalizadoRequest(
        @Size(max = 500, message = "El horario es muy largo") String horarioTexto,
        @Size(max = 500, message = "La nutrición es muy larga") String nutricionTexto,
        @DecimalMin(value = "1", message = "La meta de peso no es válida") BigDecimal metaPesoKg,
        @DecimalMin(value = "1", message = "La meta de cintura no es válida") BigDecimal metaCinturaCm) {
}