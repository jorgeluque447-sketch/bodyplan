package com.utp.bodyplan.coach;

import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PanelCoachController {

    private final PanelCoachService panelCoachService;

    @GetMapping("/api/coaches/mi-panel")
    @PreAuthorize("hasRole('ENTRENADOR')")
    public PanelCoachResponse miPanel(Authentication auth) {
        return panelCoachService.generar(Long.valueOf(auth.getName()));
    }

    @GetMapping("/api/coaches/clientes-atendidos-por-mes")
    @PreAuthorize("hasRole('ENTRENADOR')")
    public List<com.utp.bodyplan.reporte.AltaMesResponse> clientesAtendidosPorMes(Authentication auth) {
        return panelCoachService.clientesAtendidosPorMes(Long.valueOf(auth.getName()));
    }
}