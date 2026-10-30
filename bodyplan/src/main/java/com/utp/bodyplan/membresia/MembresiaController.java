package com.utp.bodyplan.membresia;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class MembresiaController {

    private final MembresiaService membresiaService;

    @GetMapping("/api/planes")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'CLIENTE')")
    public List<PlanResponse> listarPlanes() {
        return membresiaService.listarPlanes();
    }

    @PostMapping("/api/clientes/{id}/membresia")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public MembresiaResponse registrarPago(@PathVariable Long id, @Valid @RequestBody RegistrarPagoRequest r) {
        return membresiaService.registrarPago(id, r);
    }

    @GetMapping("/api/clientes/{id}/membresia")
    @PreAuthorize("hasRole('ADMINISTRADOR') or #id.toString() == authentication.name")
    public MembresiaResponse obtenerDeCliente(@PathVariable Long id) {
        return membresiaService.obtenerDeCliente(id);
    }

    @GetMapping("/api/membresias")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<MembresiaResponse> listarDetalle() {
        return membresiaService.listarDetalle();
    }

    @GetMapping("/api/membresias/ingresos-por-mes")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<IngresoMesResponse> ingresosPorMes() {
        return membresiaService.ingresosPorMes();
    }
}