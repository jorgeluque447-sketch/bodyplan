package com.utp.bodyplan.rutina;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record RutinaRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80, message = "El nombre es muy largo")
        String nombre,

        @NotEmpty(message = "Agrega al menos un ejercicio")
        @Valid
        List<EjercicioEnRutinaRequest> ejercicios) {
}