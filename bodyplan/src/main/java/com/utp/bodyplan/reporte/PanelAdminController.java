package com.utp.bodyplan.reporte;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PanelAdminController {

    private final PanelAdminService panelAdminService;

    @GetMapping("/api/reportes/panel-admin")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public PanelAdminResponse panelAdmin() {
        return panelAdminService.generar();
    }
}