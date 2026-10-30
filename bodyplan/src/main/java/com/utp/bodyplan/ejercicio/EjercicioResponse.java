package com.utp.bodyplan.ejercicio;

public record EjercicioResponse(
        Long id,
        String nombre,
        String grupoMuscular,
        String descripcion,
        String comoHacerlo,
        String fotoUrl,
        boolean estado) {

    public static EjercicioResponse de(Ejercicio e) {
        return new EjercicioResponse(e.getId(), e.getNombre(), e.getGrupoMuscular(),
                e.getDescripcion(), e.getComoHacerlo(), e.getFotoUrl(), e.isEstado());
    }
}