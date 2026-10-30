package com.utp.bodyplan.membresia;

import java.math.BigDecimal;

public record PlanResponse(
        Long id, String nombre, BigDecimal precio, Integer diasDuracion,
        BigDecimal descuentoPorcentaje, String beneficio, boolean estado) {

    public static PlanResponse de(PlanMembresia p) {
        return new PlanResponse(p.getId(), p.getNombre(), p.getPrecio(), p.getDiasDuracion(),
                p.getDescuentoPorcentaje(), p.getBeneficio(), p.isEstado());
    }
}