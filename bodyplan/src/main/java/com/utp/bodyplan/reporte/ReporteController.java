package com.utp.bodyplan.reporte;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping("/api/reportes/coaches")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENTRENADOR')")
    public List<ReporteCoachResponse> reporteCoaches(Authentication auth) {
        List<ReporteCoachResponse> todos = reporteService.generar();
        boolean esAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR"));
        if (esAdmin) return todos;

        Long miId = Long.valueOf(auth.getName());
        return todos.stream().filter(r -> r.idCoach().equals(miId)).toList();
    }
}