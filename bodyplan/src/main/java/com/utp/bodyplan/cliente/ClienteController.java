package com.utp.bodyplan.cliente;

import com.utp.bodyplan.coach.EstadoRequest;
import com.utp.bodyplan.common.PaginaResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class ClienteController {

    private final ClienteService clienteService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteResponse crear(@Valid @RequestBody ClienteRequest r) {
        return clienteService.crear(r);
    }

    @GetMapping
    public PaginaResponse<ClienteResponse> listar(
            @RequestParam(required = false) String buscar,
            @RequestParam(defaultValue = "0") int pagina) {
        return clienteService.listar(buscar, pagina);
    }

    @GetMapping("/{id}")
    public ClienteResponse obtener(@PathVariable Long id) {
        return clienteService.obtener(id);
    }

    @PutMapping("/{id}")
    public ClienteResponse actualizar(@PathVariable Long id, @Valid @RequestBody ClienteActualizarRequest r) {
        return clienteService.actualizar(id, r);
    }

    @PatchMapping("/{id}/estado")
    public ClienteResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest r) {
        return clienteService.cambiarEstado(id, r.activo());
    }

    @PutMapping("/{id}/coach")
    public ClienteResponse asignarCoach(@PathVariable Long id, @Valid @RequestBody AsignarCoachRequest r) {
        return clienteService.asignarCoach(id, r.idCoach());
    }
    @GetMapping("/mis-clientes")
    @PreAuthorize("hasRole('ENTRENADOR')")
    public PaginaResponse<ClienteResponse> misClientes(Authentication auth) {
        return clienteService.misClientes(Long.valueOf(auth.getName()));
    }

    @PutMapping("/{id}/plan")
    @PreAuthorize("hasRole('ENTRENADOR')")
    public ClienteResponse actualizarPlan(@PathVariable Long id, @Valid @RequestBody PlanPersonalizadoRequest r,
                                           Authentication auth) {
        return clienteService.actualizarPlan(id, Long.valueOf(auth.getName()), r);
    }
    @GetMapping("/{id}/mi-perfil")
    @PreAuthorize("#id.toString() == authentication.name")
    public ClienteResponse miPerfil(@PathVariable Long id) {
        return clienteService.obtener(id);
    }
}