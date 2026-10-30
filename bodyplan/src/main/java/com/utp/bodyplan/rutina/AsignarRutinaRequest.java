package com.utp.bodyplan.rutina;

import jakarta.validation.constraints.NotNull;

public record AsignarRutinaRequest(@NotNull(message = "Elige una rutina") Long idRutina) {
}