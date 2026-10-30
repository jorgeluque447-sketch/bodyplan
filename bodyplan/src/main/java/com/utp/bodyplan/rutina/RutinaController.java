package com.utp.bodyplan.rutina;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class RutinaController {

    private final RutinaService rutinaService;

    @PostMapping("/api/rutinas")
    @PreAuthorize("hasRole('ENTRENADOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public RutinaResponse crear(@Valid @RequestBody RutinaRequest r, Authentication auth) {
        return rutinaService.crear(Long.valueOf(auth.getName()), r);
    }

    @GetMapping("/api/rutinas/mias")
    @PreAuthorize("hasRole('ENTRENADOR')")
    public List<RutinaResponse> listarMias(Authentication auth) {
        return rutinaService.listarDeCoach(Long.valueOf(auth.getName()));
    }

    @GetMapping("/api/rutinas/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENTRENADOR')")
    public RutinaResponse obtener(@PathVariable Long id) {
        return rutinaService.obtener(id);
    }

    @PutMapping("/api/clientes/{idCliente}/rutina")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENTRENADOR')")
    public void asignar(@PathVariable Long idCliente, @Valid @RequestBody AsignarRutinaRequest r,
                         Authentication auth) {
        boolean esAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR"));
        rutinaService.asignar(Long.valueOf(auth.getName()), esAdmin, idCliente, r.idRutina());
    }

    @GetMapping("/api/clientes/{idCliente}/rutina")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENTRENADOR') or #idCliente.toString() == authentication.name")
    public RutinaClienteResponse rutinaDeCliente(@PathVariable Long idCliente) {
        return rutinaService.rutinaDeCliente(idCliente);
    }
}