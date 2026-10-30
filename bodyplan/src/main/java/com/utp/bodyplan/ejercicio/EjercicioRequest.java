package com.utp.bodyplan.ejercicio;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EjercicioRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre es muy largo")
        String nombre,

        @NotBlank(message = "El grupo muscular es obligatorio")
        @Size(max = 40, message = "El grupo muscular es muy largo")
        String grupoMuscular,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 255, message = "La descripción es muy larga")
        String descripcion,

        @NotBlank(message = "Explica cómo hacerlo")
        @Size(max = 500, message = "El texto es muy largo")
        String comoHacerlo) {
}