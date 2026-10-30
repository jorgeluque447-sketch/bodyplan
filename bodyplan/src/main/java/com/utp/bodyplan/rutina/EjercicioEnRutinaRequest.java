package com.utp.bodyplan.rutina;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EjercicioEnRutinaRequest(
        @NotNull(message = "Elige un ejercicio") Long idEjercicio,
        @NotNull @Min(value = 1, message = "Las series deben ser al menos 1") Integer series,
        @NotBlank(message = "Indica las repeticiones") String repeticiones,
        @Min(value = 0, message = "El descanso no puede ser negativo") Integer descansoSegundos) {
}