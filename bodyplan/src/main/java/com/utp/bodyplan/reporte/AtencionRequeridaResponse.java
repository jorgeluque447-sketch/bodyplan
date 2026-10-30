package com.utp.bodyplan.reporte;

public record AtencionRequeridaResponse(
        long sinEntrenar14Dias,
        long porVencer,
        long coachesBajoPuntaje,
        long rutinasPorRenovar) {
}