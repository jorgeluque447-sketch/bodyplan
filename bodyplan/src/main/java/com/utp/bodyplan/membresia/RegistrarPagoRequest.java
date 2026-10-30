package com.utp.bodyplan.membresia;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record RegistrarPagoRequest(
        @NotNull(message = "Elige un plan") Long idPlan,

        @NotBlank(message = "Elige un medio de pago")
        @Pattern(regexp = "EFECTIVO|TARJETA|TRANSFERENCIA|MERCADO_PAGO", message = "Medio de pago no válido")
        String medioPago) {
}