package com.utp.bodyplan.reporte;

import java.math.BigDecimal;
import java.util.List;

public record PanelAdminResponse(
        List<AltaMesResponse> altasPorMes,
        BigDecimal ingresosMes,
        List<EventoActividadResponse> actividadReciente,
        AtencionRequeridaResponse atencionRequerida) {
}