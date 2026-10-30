package com.utp.bodyplan.coach;

import java.util.List;

public record PanelCoachResponse(
        int clientes,
        int entrenaronHoy,
        int rutinasPorRenovar,
        int sinRegistrar,
        List<ClienteFilaPanelResponse> filas) {
}