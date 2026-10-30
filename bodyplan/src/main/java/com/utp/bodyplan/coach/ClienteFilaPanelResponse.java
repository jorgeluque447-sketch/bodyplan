package com.utp.bodyplan.coach;

public record ClienteFilaPanelResponse(
        Long id,
        String nombre,
        String rutina,
        String ultimaSesion,
        int cumplimientoPorcentaje,
        String estado) {
}