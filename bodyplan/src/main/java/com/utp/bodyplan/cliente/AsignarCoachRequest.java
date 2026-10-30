package com.utp.bodyplan.cliente;

import jakarta.validation.constraints.NotNull;

public record AsignarCoachRequest(@NotNull(message = "Debes elegir un coach") Long idCoach) {
}